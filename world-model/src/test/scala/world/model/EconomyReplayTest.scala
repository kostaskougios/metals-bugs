package world.model
import game.AbstractFunSuite
import world.model.WorldBuilders.*

class EconomyReplayTest extends AbstractFunSuite:
  val er = EconomyReplay()
  test("adds revenue"):
    val p1      = humanPlayer("one", money = 10)
    val p2      = humanPlayer("two", money = 5)
    val players = Seq(p1, p2)
    val di      = designInstance(player = p1.toRef, rootPartInstance = partInstance(partDef = partDef(economyCapability = economyCapability(0.2))))
    val tg      = troopsGame(players = players, diMap = designInstancesMap(di))
    val uTg     = er.calcStepNow(tg, ReplayCache(tg))
    uTg.players.map(_.money) should be(Seq(10 + 0.2 * Replay.RunOnceEveryFrames, 5))
