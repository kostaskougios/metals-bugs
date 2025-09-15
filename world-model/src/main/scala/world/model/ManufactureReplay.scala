package world.model
import game.utils.LoggerFactory.loggerFor
import world.model.Replay.ManufactureRunsAt
import world.model.Replay.RunOnceEveryFrames

class ManufactureReplay:
  // this runs once every RunOnceEveryFrames
  def calcStep(tg: TroopsGame, replayCache: ReplayCache): TroopsGame =
    if tg.time % RunOnceEveryFrames == ManufactureRunsAt then calcStepNow(tg, replayCache)
    else tg

  def calcStepNow(tg: TroopsGame, replayCache: ReplayCache): TroopsGame =
    val manufacturingDiPis = replayCache
      .fullyBuild(tg)
      .flatMap: di =>
        di.notDestroyedPartsIncludingThisIfNotDestroyed
          .filter(pi => pi.hasManufacturingCapability && !pi.orders.manufacture.isEmpty)
          .map: pi =>
            DiPiRef(di.toRef, pi.toRef)
    manufacturingDiPis.foldLeft(tg): (tg, dipi) =>
      manufacture(tg, dipi)

  def manufacture(tg: TroopsGame, dipiRef: DiPiRef): TroopsGame =
    (for
      di     <- tg.refOpt(dipiRef.di)
      pi     <- di.refOpt(dipiRef.pi)
      player <- tg.refOpt(di.player)
      manufactureOrders = pi.orders.manufacture.orders if manufactureOrders.nonEmpty
    yield
      val mo          = manufactureOrders(tg.time.time % manufactureOrders.size)
      val item        = mo.item
      val currentLoad = itemLoadFor(di, item)
      if currentLoad.loaded < currentLoad.max + mo.max then
        item match
          case item: HasCost => manufacture(tg, player, di, pi, item)
          case _             =>
            loggerFor(this).warn(s"Item $item is not a HasCost item")
            tg
      else tg
    ).getOrElse(tg)

  def manufacture(tg: TroopsGame, player: Player, di: DesignInstance, pi: PartInstance, item: ItemLike[?] & HasCost): TroopsGame =
    val workCost           = item.cost.work
    val dWork              = pi.manufacturingCapability.manufacturingSpeed * RunOnceEveryFrames
    def ru(r: Double)      = dWork * r / workCost
    val manufactureCostRes = item.cost.resources.map(rc => rc.copy(cost = ru(rc.cost)))
    val moneyCost          = ru(item.cost.money)
    val qty                = dWork / workCost
    if di.canSpend(manufactureCostRes) && player.canSpend(moneyCost) then
      val uDi                   = di.spend(manufactureCostRes)
      val (loadedDi, remaining) = uDi.loadItem(item, qty)
      if remaining > 0 then
        // can't load manufacturer items,abort
        tg
      else tg |+ loadedDi |+ player.spend(moneyCost)
    else tg

  private def itemLoadFor(di: DesignInstance, item: ItemLike[?]): CurrentLoad =
    di.notDestroyedPartsIncludingThisIfNotDestroyed.flatMap(_.load.find(item).map(l => CurrentLoad(l.count, l.max))).foldLeft(CurrentLoad.Zero)(_ + _)

private case class CurrentLoad(loaded: Double, max: Int):
  def +(l: CurrentLoad) = CurrentLoad(loaded + l.loaded, max + l.max)
object CurrentLoad:
  val Zero = CurrentLoad(0, 0)
