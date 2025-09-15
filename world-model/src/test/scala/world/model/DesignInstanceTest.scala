package world.model

import game.AbstractFunSuite
import world.model.WorldBuilders.*
import world.model.ordnance.OrdnanceDef

class DesignInstanceTest extends AbstractFunSuite:
  test("loadItem"):
    val di                    = designInstance(rootPartInstance = partInstance(1, partDef = partDef(1, carryCapability = carryCapability(100))))
    val (loadedDi, remaining) = di.loadItem(OrdnanceDef.HE45mm, 2)
    remaining should be(0)
    val loads                 = loadedDi.partInstancesWithLoad.flatMap(_.load.items)
    loads.map(_.count) should be(Seq(2))
    loads.map(_.item) should be(Seq(OrdnanceDef.HE45mm))

  test("loadItem and fit them to multiple part instances"):
    val di                    = designInstance(rootPartInstance =
      partInstance(
        1,
        partDef = partDef(1, carryCapability = carryCapability(1)),
        children = List(
          partInstance(2, partDef = partDef(2, carryCapability = carryCapability(2)))
        )
      )
    )
    val (loadedDi, remaining) = di.loadItem(ordnanceDef(), 30)
    remaining should be(10.0 +- 0.01)
    val loads                 = loadedDi.partInstancesWithLoad.flatMap(_.load.items)
    loads.map(_.count.toInt) should be(Seq(6, 13))

  test("canSpend positive"):
    val di = designInstance(rootPartInstance =
      partInstance(
        1,
        partDef = partDef(1, carryCapability = carryCapability(100)),
        children = List(
          partInstance(2, partDef = partDef(2, carryCapability = carryCapability(100))).loadItemIgnoreRemaining(ResourceDef.Coal, 10)
        )
      ).loadItemIgnoreRemaining(ResourceDef.Wood, 10)
    )
    di.canSpend(List(resourceCost(ResourceDef.Wood, 10), resourceCost(ResourceDef.Coal, 10))) should be(true)

  test("canSpend negative, not enough"):
    val di = designInstance(rootPartInstance =
      partInstance(
        partDef = partDef(1, carryCapability = carryCapability(100)),
        children = List(
          partInstance(2, partDef = partDef(2, carryCapability = carryCapability(100))).loadItemIgnoreRemaining(ResourceDef.Coal, 10)
        )
      ).loadItemIgnoreRemaining(ResourceDef.Wood, 10)
    )
    di.canSpend(List(resourceCost(ResourceDef.Wood, 10), resourceCost(ResourceDef.Coal, 11))) should be(false)

  test("canSpend negative, no resources"):
    val di = designInstance(rootPartInstance =
      partInstance(
        partDef = partDef(1, carryCapability = carryCapability(100))
      )
    )
    di.canSpend(List(resourceCost(ResourceDef.Wood, 10))) should be(false)

  test("spend positive"):
    val di  = designInstance(rootPartInstance =
      partInstance(
        partDef = partDef(carryCapability = carryCapability(100)),
        children = List(
          partInstance(2, partDef = partDef(2, carryCapability = carryCapability(100))).loadItemIgnoreRemaining(ResourceDef.Coal, 10)
        )
      ).loadItemIgnoreRemaining(ResourceDef.Wood, 10)
    )
    val uDi = di.spend(List(resourceCost(ResourceDef.Wood, 5), resourceCost(ResourceDef.Coal, 8)))
    uDi.rootPartInstance.load.items.map(_.toItemCountTuple) should be(List((ResourceDef.Wood, 5)))
    uDi.rootPartInstance.children.flatMap(_.load.items.map(_.toItemCountTuple)) should be(List((ResourceDef.Coal, 2)))
