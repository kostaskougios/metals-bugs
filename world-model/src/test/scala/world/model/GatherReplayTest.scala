package world.model

import game.AbstractFunSuite
import world.model.Types.Capacity
import world.model.WorldBuilders.*
import world.util.CoordsXZCache

class GatherReplayTest extends AbstractFunSuite:
  val replay = GatherReplay(CoordsXZCache())
  val map    = map3D(4, 4)
    .fill(0, 0, 4, 4, 0, HexDef.Grass)
    .withResources(
      List(
        coal(coordsXZ(1, 1), 1000)
      )
    )

  test("end to end"):
    val (di, pi) = createDiPi()
    val tg       = troopsGame(diMap = designInstancesMap(di), map = map)
    val uPi      = replay.calcStepNow(tg, ReplayCache(tg)).ref(di, pi)
    uPi.load.items.map(il => (il.item, il.count)) should be(List((ResourceDef.Coal, 1.5 * Replay.RunOnceEveryFrames)))

  test("end to end negative, too far"):
    val (di, pi) = createDiPi(at = coords(3, 0, 1))
    val tg       = troopsGame(diMap = designInstancesMap(di), map = map)
    val uPi      = replay.calcStepNow(tg, ReplayCache(tg)).ref(di, pi)
    uPi.load.items should be(Nil)

  test("gathers"):
    val (di, pi) = createDiPi()
    val tg       = troopsGame(diMap = designInstancesMap(di), map = map)
    val uPi      = replay.gather(tg, Gatherer(di.toRef, pi.toRef)).ref(di, pi)
    uPi.load.items.map(il => (il.item, il.count)) should be(List((ResourceDef.Coal, 1.5 * Replay.RunOnceEveryFrames)))

  private def createDiPi(at: Coords = coords(1, 0, 1), carryCapacity: Capacity = 1000, drillSpeed: Double = 1.5) =
    val pi = partInstance(partDef =
      partDef(
        carryCapability = carryCapability(carryCapacity),
        drillCapability = drillCapability(Map(ResourceDef.Coal -> drillSpeed * 1000))
      )
    )
    val di = designInstance(coords = at, rootPartInstance = pi)
    (di, pi)
