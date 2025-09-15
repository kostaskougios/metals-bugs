package world.model

import world.model.Replay.GatherRunsAt
import world.model.Replay.RunOnceEveryFrames
import world.util.CoordsXZCache

class GatherReplay(coordsXZCache: CoordsXZCache):
  // this runs once every RunOnceEveryFrames
  def calcStep(troopsGame: TroopsGame, replayCache: ReplayCache): TroopsGame =
    if troopsGame.time % RunOnceEveryFrames == GatherRunsAt then calcStepNow(troopsGame, replayCache)
    else troopsGame

  def calcStepNow(troopsGame: TroopsGame, replayCache: ReplayCache): TroopsGame =
    gatherers(troopsGame, replayCache).foldLeft(troopsGame): (tg, gatherer) =>
      gather(tg, gatherer)

  def gatherers(tg: TroopsGame, replayCache: ReplayCache): Iterable[Gatherer] =
    for
      di <- replayCache.fullyBuild(tg)
      pi <- di.notDestroyedPartsIncludingThisIfNotDestroyed if pi.hasGatherCapability
    yield Gatherer(di.toRef, pi.toRef)

  def gather(tg: TroopsGame, gatherer: Gatherer): TroopsGame =
    val di               = tg.ref(gatherer.diRef)
    val pi               = di.ref(gatherer.piRef)
    val cap              = pi.gatherCapability
    val validResourceIds = cap.canGatherResourceIds
    val nearBy           = coordsXZCache.nearbyXZ(di.coords.toXZ, cap.range, tg.map)
    val resources        = nearBy.iterator
      .flatMap(tg.map.resourcesAt)
      .filter: res =>
        validResourceIds(res.resourceDef.id)
      .map(r => (r, cap.gatherSpeedPerResourceId(r.resourceDef.id)))
      .toList

    val (uDi, loaded) = resources.foldLeft((di, false)):
      case ((di, loaded), (res, speed)) =>
        val qty              = speed * Replay.Dt * RunOnceEveryFrames
        val (uDi, remaining) = di.loadItem(res.resourceDef, qty)
        (uDi, loaded || remaining < qty)
    // if it was able to actually load any drilled resource then we will apply the drill, otherwise ignore
    if loaded then
      val uPi = uDi.ref(pi)
      tg |+ (uDi |+ uPi)
    else tg

private case class Gatherer(diRef: DesignInstanceRef, piRef: PartInstanceRef)
