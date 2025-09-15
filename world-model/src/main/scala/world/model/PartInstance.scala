package world.model

import game.model.*
import game.utils.to2DigitDecimalPointString
import monocle.syntax.all.*
import org.easygame.maths.MathExt.min
import org.easygame.model.*
import world.model.Types.Capacity
import world.model.capabilities.*
import world.model.design.*
import world.model.ordnance.OrdnanceDef

final case class PartInstance(
    id: Int,                             /* unique within a DesignInstance, same as part.id of a Design */
    occupyingSlot: String,
    partDef: PartDef,
    override val color1Override: Option[ColorRGBA] = None,
    override val color2Override: Option[ColorRGBA] = None,
    children: Seq[PartInstance] = Nil,
    load: Load = Load.Empty,
    position: Vector3d = Vector3d.Zero,
    rotation: Vector3d = Vector3d.Zero,
    detachedFromParent: Boolean = false, // detached from parent (i.e. for rendering purposes)
    visible: Boolean = true,
    damage: Double = 0,                  // 0..1 value of damage % taken
    workProgress: WorkProgress = WorkProgress(),
    supplying: List[Supplying] = Nil,
    workDone: Double = 0,                /* up to cost.work */
    orders: Orders = Orders.Empty,
    animators: List[PartInstanceAnimator] = Nil
) extends IsPart[PartInstance]:
  export partDef.cost
  export partDef.isStaticBuilding

  override def scale = partDef.scale

  def explode(time: ReplayTime, velocity: Vector3d, prs: PositionRotationScale) = this |+ ExplodedPartInstanceAnimator(time, velocity, prs)
  def withVisible(v: Boolean): PartInstance                                     = copy(visible = v)

  def |+(animator: PartInstanceAnimator): PartInstance = copy(animators = animators |+ animator)
  def |-(animator: PartInstanceAnimator): PartInstance = copy(animators = animators |- animator)

  def name: String                      = partDef.name
  def isFullyBuildOnlyThisPart: Boolean = workDone >= cost.work
  def isFullyBuildDeep: Boolean         = notDestroyedPartsIncludingThisIfNotDestroyed.forall(_.isFullyBuildOnlyThisPart)
  def remainingWork: Double             = cost.work - workDone
  def workDoneRatio: Double             = workDone / cost.work

  def withBuilding(building: Option[Building]): PartInstance = this.focus(_.orders.building).replace(building)
  def withMarkToFix(m: Boolean): PartInstance                = this.focus(_.orders.markToFix).replace(m)
  def withLastTarget(lastTarget: DiPiRef): PartInstance      = this.focus(_.orders.lastTarget).replace(Some(lastTarget))
  def withLastFired(t: ReplayTime): PartInstance             = copy(workProgress = workProgress.withLastFired(t))

  /** progresses the build by `work`. The returning DesignInstance may be fullyBuild.
    */
  def progressBuild(work: Double): PartInstance = this
    .focus(_.workDone)
    .modify: workDone =>
      val c  = cost.work
      val wd = if workDone + work + 0.00001 > c then c else workDone + work
      wd

  def toRef: PartInstanceRef = PartInstanceRef(id)

  override def armourCapability: ArmourCapability                 = partDef.armourCapability
  override def activeArmourCapability: ArmourCapability           = if isDestroyedOnlyThisPart then ArmourCapability.None else armourCapability
  override def attackCapability: AttackCapability                 = partDef.attackCapability
  override def activeAttackCapability: AttackCapability           = if isDestroyedOnlyThisPart then AttackCapability.None else attackCapability
  override def carryCapability: CarryCapability                   = partDef.carryCapability
  override def activeCarryCapability: CarryCapability             = if isDestroyedOnlyThisPart then CarryCapability.None else carryCapability
  override def engineeringCapability: EngineeringCapability       = partDef.engineeringCapability
  override def activeEngineeringCapability: EngineeringCapability = if isDestroyedOnlyThisPart then EngineeringCapability.None else engineeringCapability
  override def fuelLoadCapability: FuelLoadCapability             = partDef.fuelLoadCapability
  override def activeFuelLoadCapability: FuelLoadCapability       = if isDestroyedOnlyThisPart then FuelLoadCapability.None else fuelLoadCapability
  override def logisticsCapability: LogisticsCapability           = partDef.logisticsCapability
  override def activeLogisticsCapability: LogisticsCapability     = if isDestroyedOnlyThisPart then LogisticsCapability.None else logisticsCapability
  override def moveCapability: MoveCapability                     = partDef.moveCapability
  override def activeMoveCapability: MoveCapability               = if isDestroyedOnlyThisPart then MoveCapability.None else moveCapability
  override def gatherCapability: GatherCapability                 = partDef.gatherCapability
  override def activeGatherCapability: GatherCapability           = if isDestroyedOnlyThisPart then GatherCapability.None else gatherCapability
  override def economyCapability: EconomyCapability               = partDef.economyCapability
  override def activeEconomyCapability: EconomyCapability         = if isDestroyedOnlyThisPart then EconomyCapability.None else economyCapability
  override def manufacturingCapability: ManufacturingCapability   = partDef.manufacturingCapability
  override def activeManufacturingCapability                      = if isDestroyedOnlyThisPart then ManufacturingCapability.None else manufacturingCapability

  override def withChildren(children: Seq[PartInstance]): PartInstance = copy(children = children)

  def supplying(s: List[Supplying]): PartInstance =
    copy(supplying = s, workProgress = workProgress.copy(supplyCapacityCarriedOver = 0, suppliedCount = workProgress.suppliedCount + 1))
  def clearSupplying: PartInstance                = copy(supplying = Nil, workProgress = workProgress.resetSupplyCapacityCarriedOver)

  def replacePartInstance(part: PartInstance): PartInstance = if id == part.id then part else copy(children = children.map(_.replacePartInstance(part)))

  def renderContinuousOnMap: Boolean =
    partDef.renderContinuousOnMap || children.exists(_.renderContinuousOnMap)

  def loadFuel(amount: Double): (PartInstance, Double) =
    val (newLoad, remaining) = load.loadFuel(amount, fuelLoadCapability.fuel)
    (copy(load = newLoad), remaining)

  def loadItemIgnoreRemaining(item: ItemLike[?], amount: Int): PartInstance = loadItem(item, amount)._1

  def refOpt(item: ItemLike[?]): Option[ItemLoad] = load.items.findById(item.id)
  def ref(item: ItemLike[?]): ItemLoad            = load.items.getById(item.id)

  /** load ordnance and return the remaining amount if it couldn't load the full amount
    */
  def loadItem(item: ItemLike[?], amount: Double): (PartInstance, Double) =
    if !hasCarryCapability then throw IllegalStateException(s"loadOrdnance called on PI with no carry capability")
    val (newLoad, remaining) = load.loadItem(item, amount, carryCapability.capacity)
    (copy(load = newLoad), remaining)

  def canLoadAtLeast1Item(item: ItemLike[?]): Boolean =
    hasCarryCapability && load.loadItem(item, 1, carryCapability.capacity)._2 <= 0

  export load.canUnloadAtLeast
  export load.canSpend

  def spend(cost: ResourceCost): PartInstance        = copy(load = load.spend(cost))
  def spend(costs: List[ResourceCost]): PartInstance = copy(load = load.spend(costs))

  def unloadItem(item: ItemLike[?], amount: Double): PartInstance =
    copy(load = load.unloadItem(item, amount))

  def withPosition(pos: Vector3d): PartInstance                                   = copy(position = pos)
  def withRotation(rot: Vector3d): PartInstance                                   = copy(rotation = rot)
  def withPositionAndRotation(pos: Vector3d, rot: Vector3d): PartInstance         = copy(position = pos, rotation = rot)
  def withPositionAndRotationDetached(pos: Vector3d, rot: Vector3d): PartInstance = copy(position = pos, rotation = rot, detachedFromParent = true)

  def changeManufactureConfig(mc: ManufactureConfig): PartInstance = this.focus(_.orders.manufacture).modify(_.changeConfig(mc))
  def removeManufactureConfig: PartInstance                        = this.focus(_.orders.manufacture).modify(_.removeConfig)

  def changeLoadConfig(lc: LoadConfig): PartInstance = copy(load = load.changeLoadConfig(lc))
  def removeLoadConfig: PartInstance                 = copy(load = load.removeLoadConfig)

  def |+(ordnanceLoad: ItemLoad): PartInstance = copy(load = load |+ ordnanceLoad)

  /** DON'T USE, prefer relativePositionRotationScaleDownToButNotIncluding
    */
  private[model] def relativePositionFromThisPart(slots: List[String], lastSlotPosition: Vector3d = Vector3d.Zero): Vector3d =
    slots match
      case currentSlot :: tail =>
        val slot     = partDef.slot(currentSlot)
        val childPos = children
          .find(_.occupyingSlot == currentSlot)
          .map: childP =>
            childP.position + childP.relativePositionFromThisPart(tail, lastSlotPosition)
          .getOrElse:
            if tail.isEmpty then Vector3d.Zero else throw IllegalArgumentException(s"can't trace slots $slots")
        val slotPos  = (slot.position * partDef.scale).positionRotated(rotation) + partDef.mapDPosition
        slotPos + (childPos * slot.scale * partDef.scale).positionRotated(slot.rotation + rotation)
      case Nil                 => (lastSlotPosition * partDef.scale).positionRotated(rotation) + partDef.mapDPosition

  def relativePositionOfPartFromThisPart(
      partToFindPositionFor: PartInstance,
      lastSlots: List[String] = Nil,
      lastSlotPosition: Vector3d = Vector3d.Zero
  ): Vector3d =
    val slots = trace(partToFindPositionFor).tail.map(_.occupyingSlot) ++ lastSlots
    relativePositionFromThisPart(slots, lastSlotPosition)

  def damaged(time: ReplayTime, by: Double) =
    val newDamage   = if isFullyBuildOnlyThisPart then min(1, damage + by) else 1.0 // when 1 then the part is destroyed
    val isDestroyed = newDamage >= 1
    copy(
      damage = newDamage,
      workProgress = workProgress.hitAt(time),
      load = if isDestroyed then Load.Empty else load,
      orders = orders.copy(building = if isDestroyed then None else orders.building),
      animators = animators |+ HitAnimator
    )

  private def convertDestroyedToBuilding0: PartInstance =
    copy(
      workProgress = workProgress.clearLastHitAt,
      animators = Nil,
      rotation = Vector3d.Zero,
      position = Vector3d.Zero,
      detachedFromParent = false,
      visible = !isDestroyedOnlyThisPart
    )

  def convertDestroyedToBuilding: PartInstance =
    if !isDamagedOnlyThisPart then throw IllegalStateException("this shouldn't be called on non-destroyed PIs")
    val ch = children.map(_.convertDestroyedToBuilding0)
    copy(
      damage = 0,
      workDone = cost.work - cost.work * damage,
      workProgress = workProgress.clearLastHitAt,
      animators = Nil,
      rotation = Vector3d.Zero,
      position = Vector3d.Zero,
      detachedFromParent = false,
      visible = true,
      children = ch
    ).withMarkToFix(false)

  def isDamagedOnlyThisPart: Boolean                                     = damage > 0
  override def isDestroyedOnlyThisPart: Boolean                          = damage >= 1
  def isAnyPartDamagedOrDestroyedAndNotMarkedToFixIncludingThis: Boolean =
    (isDamagedOnlyThisPart && !orders.markToFix) || children.exists(_.isAnyPartDamagedOrDestroyedAndNotMarkedToFixIncludingThis)

  lazy val notDestroyedPartsIncludingThisIfNotDestroyed: Seq[PartInstance] = thisAndChildrenDeepFiltered(!_.isDestroyedOnlyThisPart)

  /** 0..1 value of the percentage of used carry capacity
    */
  def usedCarryCapacity: Double = load.itemsSpaceOccupied / carryCapability.capacity

  def canUseOrdnance(o: OrdnanceDef): Boolean = usableOrdinances.containsSameId(o)

  def usableOrdinances: Seq[OrdnanceDef] = activeAttackCapability.ordnance.distinctById

  def enableDisableManufacturing(item: ItemLike[?], onOff: Boolean): PartInstance =
    this
      .focus(_.orders.manufacture.orders)
      .modify: mo =>
        if onOff then mo |+ ManufactureOrder(item, 10)
        else mo.removeById(item.id)

  def enableDisableItemLoad(item: ItemLike[?], onOff: Boolean): PartInstance =
    if onOff then maxItemOrders(item, item.maxRequiredSupply)
    else maxItemOrders(item, 0)

  def maxManufactureOrder(item: ItemLike[?], max: Int): PartInstance =
    this.focus(_.orders.manufacture.orders).modify(_ |+ ManufactureOrder(item, max))

  def maxItemOrders(item: ItemLike[?], max: Int): PartInstance =
    this
      .focus(_.load.items)
      .modify: ol =>
        val toAdd = ol.findById(item.id).map(_.withMax(max)).getOrElse(ItemLoad(item, 0, max))
        if max == 0 && toAdd.count == 0 then ol |- toAdd
        else ol |+ toAdd

  def maxItemRequired(item: ItemLike[?]): Int         = load.items.findById(item.id).map(_.max).getOrElse(0)
  def itemLoaded(item: ItemLike[?]): Option[Capacity] = refOpt(item).map(_.count)

  def damagedNotMarkedToFix: Seq[PartInstance] = thisAndChildrenDeep.filter(pi => pi.damage > 0 && !pi.orders.markToFix)

  def logisticsPriorityOrders: Int               = orders.logisticsPriority.getOrElse(partDef.carryCapability.logisticsPriority)
  def withLogisticsPriorityOrders(priority: Int) = this.focus(_.orders.logisticsPriority).replace(Some(priority))

  def ordnanceMinSupplyFactor: Option[Double] =
    if hasCarryCapability then
      val f = load.items.map(o => o.count / o.max.toDouble).minOption.getOrElse(1.0)
      Some(f)
    else None

  def suppliesState: SuppliesState =
    if usedCarryCapacity < 0.8 then
      val f = ordnanceMinSupplyFactor.getOrElse(1.0)
      if f <= 0.2 then SuppliesState.NeedSupplies else if f <= 0.6 then SuppliesState.Loaded else SuppliesState.Full
    else SuppliesState.Full

  /** @return
    *   true if this has attackCapability and enough time passed since it last fired
    */
  def isReadyToFire(time: ReplayTime): Boolean =
    val c = activeAttackCapability
    if c.nonEmpty then
      val fireRate      = c.fireRate
      val maxFiringStep = 1000 - (1000 / (fireRate + 1)) / 2
      val dTime         = maxFiringStep / (fireRate + 1)
      workProgress.lastFired.time + dTime <= time.time
    else false

  def withWorkProgress(wp: WorkProgress): PartInstance = copy(workProgress = wp)

  def toSummaryString: String = s"PartInstance($id,${partDef.toSummaryString})"

  def toReportString(tabs: Int): String =
    val tabsS           = "\t" * tabs
    val childrenReports = children.map(_.toReportString(tabs + 1)).mkString("\n")
    s"""
       |$tabsS ---- $name --------
       |$tabsS Id       : $id
       |$tabsS slot     : $occupyingSlot
       |$tabsS damage   : $damage , work done: $workDone , cost work: ${cost.work} cost resources : ${cost.toSummaryString}
       |$tabsS progress : ${workProgress.toReportString}
       |$tabsS load     : ${load.items.map(i => s"${i.item.name} : ${i.count.to2DigitDecimalPointString}").mkString(", ")}
       |$tabsS animators: $animators
       |$tabsS Children :${if children.isEmpty then "None" else childrenReports}
       |""".stripMargin

  override protected def dPosition = partDef.mapDPosition

object PartInstance:
  def apply(player: Player, p: Part): PartInstance =
    val ordnance =
      if p.hasCarryCapability then
        p.loadConfig
          .map: lcRef =>
            val lc = player.ref(lcRef)
            lc.itemConfigs.map(_.toLoad)
          .getOrElse(Nil)
      else Nil
    PartInstance(p.id, p.occupyingSlot, p.partDef, p.color1Override, p.color2Override, p.children.map(pc => apply(player, pc)), Load(0, ordnance, p.loadConfig))

case class PartInstanceRef(id: Int) extends Id[Int, PartInstance]

case class WorkProgress(
    supplyCapacityCarriedOver: Capacity = 0,
    suppliedCount: Int = 0,
    lastHitAt: ReplayTime = ReplayTime.Never,
    lastFired: ReplayTime = ReplayTime.Never,
    showAsBeenHit: Boolean = false
):
  def resetSupplyCapacityCarriedOver: WorkProgress = copy(supplyCapacityCarriedOver = 0)
  def withLastFired(t: ReplayTime): WorkProgress   = copy(lastFired = t)
  def hitAt(t: ReplayTime): WorkProgress           = copy(lastHitAt = t, showAsBeenHit = true)
  def clearLastHitAt: WorkProgress                 = copy(lastHitAt = ReplayTime.Never, showAsBeenHit = false)
  def clearShowAsBeenHit: WorkProgress             = copy(showAsBeenHit = false)

  def toReportString: String =
    s"supplyCapacityCarriedOver=$supplyCapacityCarriedOver, suppliedCount=$suppliedCount, lastHitAt=${lastHitAt.time}, lastFired=${lastFired.time}, showAsBeenHit=$showAsBeenHit"

enum SuppliesState(val order: Int):
  case Full         extends SuppliesState(1) // no supplies needed
  case Loaded       extends SuppliesState(2) // need some supplies but OK
  case NeedSupplies extends SuppliesState(3) // supplies low

  def +(ss: SuppliesState) = if order >= ss.order then this else ss
