package world.model
import game.model.getByRef
import world.model.Replay.EconomyRunsAt
import world.model.Replay.RunOnceEveryFrames

class EconomyReplay:
  // this runs once every RunOnceEveryFrames
  def calcStep(tg: TroopsGame, replayCache: ReplayCache): TroopsGame =
    if tg.time % RunOnceEveryFrames == EconomyRunsAt then calcStepNow(tg, replayCache)
    else tg

  def calcStepNow(tg: TroopsGame, replayCache: ReplayCache): TroopsGame =
    val uPlayers = replayCache
      .fullyBuild(tg)
      .map: di =>
        val revenue = di.notDestroyedPartsIncludingThisIfNotDestroyed.filterNot(_.economyCapability.isEmpty).map(_.economyCapability.collectMoneySpeed).sum
        (di.player, revenue)
      .groupBy(_._1)
      .view
      .mapValues(_.map(_._2).sum)
      .map: (pRef, revenue) =>
        val p = tg.players.getByRef(pRef)
        p.addMoney(revenue * RunOnceEveryFrames)
      .toSeq

    tg |++ uPlayers
