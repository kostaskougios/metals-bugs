package world.model

import game.model.findById
import org.easygame.maths.MathExt.min
import world.model.capabilities.LogisticsCapability
import world.util.CoordsXZCache

class LogisticsReplay(coordsXZCache: CoordsXZCache):
  def calcFrame(troopsGame: TroopsGame, replayCache: ReplayCache): TroopsGame =
    val caps = calcCaps(troopsGame, replayCache)
    caps.foldLeft(troopsGame): (tg, cap) =>
      supply(tg, replayCache, cap.supplierRef, cap.supplierPartRef, cap.cap)

  def supply(
      troopsGame: TroopsGame,
      replayCache: ReplayCache,
      supplierDiRef: DesignInstanceRef,
      supplierPiRef: PartInstanceRef,
      c: LogisticsCapability
  ): TroopsGame =
    val supplierDi           = troopsGame.ref(supplierDiRef)
    val supplierPi           = supplierDi.ref(supplierPiRef)
    val nearByXZ             = coordsXZCache.nearbyXZ(supplierDi.coords.toXZ, c.range, troopsGame.map)
    val validItemToLoadIds   = supplierPi.load.items.filter(_.count > 0).map(_.item.id).toSet
    // find all potential supply target di & pi's. This seq will contain only pi's that can be actually supplied by at least 1 available ordnance
    val potentialTargetDiPis = calcPotentialTargetDiPis(troopsGame, replayCache, supplierDi, supplierPi, nearByXZ, validItemToLoadIds)
    if potentialTargetDiPis.isEmpty then notSupplyingTroopsGame(troopsGame, supplierDi, supplierPi)
    else supplyOneOfPotentialDiPis(troopsGame, supplierDi, supplierPi, c, potentialTargetDiPis)

  def calcCaps(troopsGame: TroopsGame, replayCache: ReplayCache): Iterable[LogisticsCap] =
    for
      di <- replayCache.fullyBuild(troopsGame).filter(di => !di.isMoving)
      pi <- di.notDestroyedPartsIncludingThisIfNotDestroyed
      c = pi.activeLogisticsCapability if c.nonEmpty
    yield LogisticsCap(di.toRef, pi.toRef, c)

  private def filterTargetPis(supplierDi: DesignInstance, supplierPi: PartInstance, targetDi: DesignInstance): Seq[PartInstance] =
    targetDi.notDestroyedPartsIncludingThisIfNotDestroyed.filter: pi =>
      (targetDi `!=id` supplierDi || pi `!=id` supplierPi) && pi.carryCapability.hasCapacity && supplierPi.logisticsPriorityOrders < pi.logisticsPriorityOrders

  private def calcPotentialItemsToLoad(
      targetPi: PartInstance,
      validItemIds: Set[Int]
  ): Seq[ItemLike[?]] =
    val canSupplyOrdnanceLoads = targetPi.load.items.filter(o => validItemIds(o.id))
    canSupplyOrdnanceLoads
      .filter: itemLoad =>
        val max    = itemLoad.max
        val loaded = itemLoad.count
        loaded < max && targetPi.canLoadAtLeast1Item(itemLoad.item)
      .map(_.item)

  private def calcPotentialItemsToUnload(supplierPi: PartInstance, targetPi: PartInstance): Seq[ItemLike[?]] =
    targetPi.load.items
      .filter: itemLoad =>
        val max                 = itemLoad.max
        val loaded              = itemLoad.count
        val supplierCanLoadItem = supplierPi.load.items
          .findById(itemLoad.id)
          .exists(supplierItemLoad => supplierItemLoad.count < supplierItemLoad.max)
        loaded > max && supplierCanLoadItem && supplierPi.canLoadAtLeast1Item(itemLoad.item)
      .map(_.item)

  private def filterTargetDis(troopsGame: TroopsGame, replayCache: ReplayCache, supplierDi: DesignInstance, nearByXZ: Set[CoordsXZ]) =
    replayCache
      .designInstancesIn(troopsGame, nearByXZ)
      .filter(targetDi => targetDi.isSamePlayer(supplierDi) && targetDi.isFullyBuild && !targetDi.isMoving)

  private def calcPotentialTargetDiPis(
      troopsGame: TroopsGame,
      replayCache: ReplayCache,
      supplierDi: DesignInstance,
      supplierPi: PartInstance,
      nearByXZ: Set[CoordsXZ],
      validItemIds: Set[Int]
  ): List[DiPiItem] =
    (for
      targetDi <- filterTargetDis(troopsGame, replayCache, supplierDi, nearByXZ)
      // max ordnance required (per ordnance id)
      targetPi <- filterTargetPis(supplierDi, supplierPi, targetDi)
      potentialItemsToLoad         = calcPotentialItemsToLoad(targetPi, validItemIds)
      potentialItemsToUnload       = calcPotentialItemsToUnload(supplierPi, targetPi)
      potentialItemsToLoadOrUnload = potentialItemsToLoad ++ potentialItemsToUnload
      if potentialItemsToLoadOrUnload.nonEmpty
      tryItem <- potentialItemsToLoadOrUnload
        .drop(supplierPi.workProgress.suppliedCount % potentialItemsToLoadOrUnload.size)
        .headOption
    yield DiPiItem(targetDi, targetPi, tryItem)).toList

  private def notSupplyingTroopsGame(troopsGame: TroopsGame, supplierDi: DesignInstance, supplierPi: PartInstance): TroopsGame =
    if supplierPi.supplying.isEmpty then troopsGame else troopsGame |+ (supplierDi |+ supplierPi.clearSupplying)

  private def supplyDiPiWith(
      troopsGame: TroopsGame,
      supplierDi: DesignInstance,
      supplierPi: PartInstance,
      diPiOrdToSupply: DiPiItem,
      canCarryQty: Double
  ) =
    val item     = diPiOrdToSupply.item
    val targetDi = diPiOrdToSupply.di
    val targetPi = diPiOrdToSupply.pi

    val currentLoad = targetPi.load.loadedCountOf(item)
    (for supplierLoad <- supplierPi.load.items.findById(item.id)
    yield
      val itemsAvailable               = supplierLoad.count
      val maxRequired                  = targetPi.maxItemRequired(item)
      val qtyToLoad                    = min(itemsAvailable, canCarryQty, maxRequired - currentLoad)
      // we need to load targetPi
      val (updatedTargetPi, remaining) = targetPi.loadItem(item, qtyToLoad)
      val loadedCount                  = qtyToLoad - remaining
      if loadedCount < 0 || loadedCount > qtyToLoad then throw IllegalStateException(s"loaded=$loadedCount , maxAvailableAmount=$qtyToLoad")
      val uTargetDi                    = targetDi |+ updatedTargetPi
      val utg                          =
        troopsGame |+ uTargetDi |+ (supplierDi |+ supplierPi
          .unloadItem(item, loadedCount)
          .supplying(List(Supplying(uTargetDi.coords))))
      utg
    ).getOrElse(notSupplyingTroopsGame(troopsGame, supplierDi, supplierPi))

  private def unloadDiPiWith(
      troopsGame: TroopsGame,
      supplierDi: DesignInstance,
      supplierPi: PartInstance,
      diPiOrdToSupply: DiPiItem,
      canCarryQty: Double,
      currentLoad: Double
  ) =
    val item                     = diPiOrdToSupply.item
    val targetDi                 = diPiOrdToSupply.di
    val targetPi                 = diPiOrdToSupply.pi
    val maxSupply                = targetPi.maxItemRequired(item)
    val qtyToUnload              = min(canCarryQty, currentLoad - maxSupply)
    val updatedTargetPi          = targetPi.unloadItem(item, qtyToUnload)
    val uTargetDi                = targetDi |+ updatedTargetPi
    val (uSupplierPi, remaining) = supplierPi.loadItem(item, qtyToUnload)
    val supplying                = if remaining == qtyToUnload then Nil else List(Supplying(uTargetDi.coords))
    val utg                      = troopsGame |+ uTargetDi |+ (supplierDi |+ uSupplierPi.supplying(supplying))
    utg

  private def supplyOneOfPotentialDiPis(
      troopsGame: TroopsGame,
      supplierDi: DesignInstance,
      supplierPi: PartInstance,
      c: LogisticsCapability,
      potentialTargetDiPis: List[DiPiItem]
  ): TroopsGame =
    val canCarry      = c.supplySpeed + supplierPi.workProgress.supplyCapacityCarriedOver
    val t             = supplierPi.workProgress.suppliedCount
    // take the next one in round-robin fashion and supply it
    val resuppliedOpt = for
      diPiItemToSupply <- potentialTargetDiPis.drop(t % potentialTargetDiPis.size).headOption
      item = diPiItemToSupply.item
    yield
      val targetPi    = diPiItemToSupply.pi
      val currentLoad = targetPi.load.loadedCountOf(item)
      val canCarryQty = canCarry / item.spaceOccupied
      if targetPi.maxItemRequired(item) > currentLoad then supplyDiPiWith(troopsGame, supplierDi, supplierPi, diPiItemToSupply, canCarryQty)
      else
        // we need to unload targetPi
        unloadDiPiWith(troopsGame, supplierDi, supplierPi, diPiItemToSupply, canCarryQty, currentLoad)

    resuppliedOpt.getOrElse(notSupplyingTroopsGame(troopsGame, supplierDi, supplierPi))

private case class LogisticsCap(
    supplierRef: DesignInstanceRef,
    supplierPartRef: PartInstanceRef,
    cap: LogisticsCapability
)
case class DiPiItem(di: DesignInstance, pi: PartInstance, item: ItemLike[?]):
  def toSummaryString: String = s"DiPiOrd(${di.id} - ${di.name},${pi.id}-${pi.name},${item.name}"
