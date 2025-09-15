package world.model

import scala.language.implicitConversions

import game.AbstractFunSuite
import world.model.WorldBuilders.*
import world.util.CoordsXZCache

class LogisticsReplayTest extends AbstractFunSuite:
  val logisticsReplay = LogisticsReplay(CoordsXZCache())
  val lCap15          = logisticsCapability(supplySpeed = 15)
  val ordSpace2       = ordnanceDef(id = 1, spaceOccupied = 2)
  val ordSpace3       = ordnanceDef(id = 2, spaceOccupied = 3)
  val ordSpace4       = ordnanceDef(id = 3, spaceOccupied = 4)

  test("supply"):
    new Simple1On1Scenario:
      utg.ref(supplierDi, supplierPi).load.items should be(List(itemLoad(ordSpace2, 1000 - 7.5)))
      utg.ref(targetDi, targetPi).load.items should be(List(itemLoad(ordSpace2, 7.5, 1000)))

  test("doesn't supply if supplier.logisticsPriority>target.logisticsPriority"):
    new Simple1On1Scenario:
      override def targetPi = partInstance(
        partDef = partDef(attackCapability = attackCapability(List(ordnanceToUse)), carryCapability = carryCapability(targetPiCapacity, logisticsPriority = 5)),
        load = load(items = targetPiLoad)
      )

      utg.ref(supplierDi, supplierPi).load.items should be(List(itemLoad(ordSpace2, 1000)))
      utg.ref(targetDi, targetPi).load.items.map(_.count.toInt).sum should be(0)

  test("supply doesn't exceed target's capacity"):
    new Simple1On1Scenario:
      override def targetPiCapacity = 4
      utg.ref(supplierDi, supplierPi).load.items should be(List(itemLoad(ordSpace2, 1000 - 2)))
      utg.ref(targetDi, targetPi).load.items.map(_.count) should be(List(2))

  test("doesn't supply a fully supplied DI"):
    new Simple1On1Scenario:
      override def targetPiLoad = List(itemLoad(ordSpace2, 50))
      val supPi                 = utg.ref(supplierDi, supplierPi)
      supPi.load.items should be(List(itemLoad(ordSpace2, 1000)))
      supPi.supplying should be(Nil)
      utg.ref(targetDi, targetPi).load.items.map(_.count) should be(List(50))

  test("doesn't supply other players"):
    new Simple1On1Scenario:
      override def targetDi = super.targetDi.copy(player = PlayerRef("p2"))
      utg.ref(supplierDi, supplierPi).load.items should be(List(itemLoad(ordSpace2, 1000)))
      utg.ref(targetDi, targetPi).load.items.map(_.count) should be(List(0))

  test("doesn't supply outside of the range"):
    new Simple1On1Scenario:
      override def targetDi = super.targetDi.copy(coords = (1, 1, 4))
      utg.ref(supplierDi, supplierPi).load.items should be(List(itemLoad(ordSpace2, 1000)))
      utg.ref(targetDi, targetPi).load.items.map(_.count) should be(List(0))

  test("supply all in a round-robin fashion"):
    new Simple1On1Scenario:
      def otherDi     = targetDi.copy(id = 3, coords = (1, 1, 0))
      override def tg = super.tg |+ otherDi
      val utg1        = logisticsReplay.calcFrame(utg, ReplayCache(utg))
      utg1.ref(supplierDi, supplierPi).load.items should be(List(itemLoad(ordSpace2, 1000 - 7 - 8)))
      utg1.ref(targetDi, targetPi).load.items.map(_.count) should be(List(7.5))
      utg1.ref(otherDi, targetPi).load.items.map(_.count) should be(List(7.5))

  test("supply all ordinances required"):
    new Simple1On1Scenario:
      override def supplierOrdnanceLoad: List[ItemLoad] = List(itemLoad(ordSpace2, 1000), itemLoad(ordSpace3, 1000), itemLoad(ordSpace4, 1000))
      override def targetPi: PartInstance               =
        super.targetPi
          .copy(partDef =
            partDef(
              attackCapability = attackCapability(List(ordSpace2, ordSpace3)),
              carryCapability = carryCapability(100)
            )
          )

      val utg1   = logisticsReplay.calcFrame(utg, ReplayCache(utg))
      val actual = utg1.ref(targetDi, targetPi).load.items
      actual.find(_.item == ordSpace3).map(_.count) should be(Some(5))
      actual.find(_.item == ordSpace2).map(_.count) should be(Some(7.5))
      actual.toSet should be(Set(itemLoad(item = ordSpace3, 5, 1000), itemLoad(ordSpace2, 7.5, 1000)))

  test("doesn't supply ordinances not required"):
    new Simple1On1Scenario:
      override def supplierOrdnanceLoad: List[ItemLoad] = List(itemLoad(ordSpace4, 1000))
      utg.ref(targetDi, targetPi).load.items.map(_.count) should be(List(0))

  test("obey ordinances max limit"):
    val ordSpace2Max10 = ordnanceDef(id = 1, spaceOccupied = 2, maxRequiredSupply = 5)
    new Simple1On1Scenario:
      override def ordnanceToUse = ordSpace2Max10

      utg.ref(targetDi, targetPi).load.items.head.count should be(5)

  test("unload ordinances if above max limit"):
    val ordSpace2Max10 = ordnanceDef(id = 1, spaceOccupied = 2, maxRequiredSupply = 7)
    new Simple1On1Scenario:
      override def ordnanceToUse        = ordSpace2Max10
      override def supplierOrdnanceLoad = List(itemLoad(ordnanceToUse, 1000, 1010))
      override def targetPiLoad         = List(itemLoad(ordnanceToUse, 7, 5))
      override def targetDi             = designInstance(2, coords = (1, 1, 2)) |+ targetPi
      utg.ref(targetDi, targetPi).load.items.head.count should be(5)

  class Simple1On1Scenario:
    def ordnanceToUse        = ordSpace2
    def supplierOrdnanceLoad = List(itemLoad(ordnanceToUse, 1000))
    def supplierPi           = partInstance(
      partDef = partDef(logisticsCapability = lCap15, carryCapability = carryCapability(10000, logisticsPriority = 10)),
      load = load(items = supplierOrdnanceLoad)
    )
    def supplierDi           = designInstance(1, coords = (1, 1, 1)) |+ supplierPi
    def targetPiLoad         = List.empty[ItemLoad]
    def targetPiCapacity     = 100
    def targetPi             = partInstance(
      partDef = partDef(
        attackCapability = attackCapability(List(ordnanceToUse)),
        carryCapability = carryCapability(targetPiCapacity, logisticsPriority = 10 /* we will use LogisticsPriorityOrders */ )
      ),
      load = load(items = targetPiLoad)
    ).withLogisticsPriorityOrders(50)
    def targetDi             = (designInstance(2, coords = (1, 1, 2)) |+ targetPi).requestOrdnanceAsPerWeapons
    def tg                   = troopsGame() |+ supplierDi |+ targetDi
    val utg0                 = logisticsReplay.supply(tg, ReplayCache(tg), supplierDi.toRef, supplierPi.toRef, lCap15)
    val utg                  = utg0.withTime(replayTime(1))
