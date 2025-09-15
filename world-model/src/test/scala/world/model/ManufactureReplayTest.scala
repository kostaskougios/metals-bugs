package world.model
import game.AbstractFunSuite
import world.model.Replay.RunOnceEveryFramesFactor
import world.model.ResourceDef.Iron
import world.model.WorldBuilders.*

class ManufactureReplayTest extends AbstractFunSuite:
  val replay = ManufactureReplay()
  test("manufacture"):
    val p    = humanPlayer(money = 100)
    val pi   = partInstance(
      partDef = partDef(
        carryCapability = carryCapability(100),
        manufacturingCapability = manufacturingCapability(RunOnceEveryFramesFactor)
      )
    ).loadItemIgnoreRemaining(Iron, 10)
    val di   = designInstance(rootPartInstance = pi)
    val tg   = troopsGame() |+ p |+ di
    val item = ordnanceDef(cost = buildCost(List(resourceCost(Iron, 0.1)), work = 0.1, money = 1.5))
    val uTg  = replay.manufacture(tg, p, di, pi, item)
    val uDi  = uTg.ref(di)
    val uPi  = uDi.ref(pi)
    uPi.load.items.size should be(2)
    uPi.itemLoaded(Iron) should be(Some(9.0))
    uPi.itemLoaded(item) should be(Some(10.0))
    uTg.ref(p).money should be(85.0)

  test("don't manufacture more than requested"):
    val p    = humanPlayer(money = 100)
    val item = ordnanceDef(cost = buildCost(List(resourceCost(Iron, 0.1)), work = 0.1, money = 1.5))
    val pi   = partInstance(
      partDef = partDef(
        carryCapability = carryCapability(100),
        manufacturingCapability = manufacturingCapability(RunOnceEveryFramesFactor)
      ),
      orders = orders(manufacture = manufacture(orders = List(manufactureOrder(item, 5)))),
      load = load(items = List(itemLoad(item, 5)))
    ).loadItemIgnoreRemaining(Iron, 10)
    val di   = designInstance(player = p.toRef, rootPartInstance = pi)
    val tg   = troopsGame() |+ p |+ di
    val uTg  = replay.manufacture(tg, DiPiRef(di.toRef, pi.toRef))
    val uDi  = uTg.ref(di)
    val uPi  = uDi.ref(pi)
    uPi.load.items.size should be(2)
    uPi.itemLoaded(Iron) should be(Some(10))
    uPi.itemLoaded(item) should be(Some(5))
    uTg.ref(p).money should be(100.0)
