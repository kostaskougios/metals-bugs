package world.model

import game.AbstractFunSuite
import world.model.WorldBuilders.*
import world.model.ordnance.OrdnanceDef

class LoadTest extends AbstractFunSuite:
  test("loadFuel when under capacity"):
    val (newLoad, remaining) = load(fuelAmount = 50).loadFuel(10, 100)
    newLoad.fuelAmount should be(60)
    remaining should be(0)

  test("loadFuel when under capacity but reaching capacity"):
    val (newLoad, remaining) = load(fuelAmount = 50).loadFuel(10, 55)
    newLoad.fuelAmount should be(55)
    remaining should be(5)

  test("loadFuel when at capacity"):
    val (newLoad, remaining) = load(fuelAmount = 50).loadFuel(10, 50)
    newLoad.fuelAmount should be(50)
    remaining should be(10)

  test("loadFuel when over capacity"):
    val (newLoad, remaining) = load(fuelAmount = 50).loadFuel(10, 40)
    newLoad.fuelAmount should be(40)
    remaining should be(20)

  test("loadOrdnance, can fully load"):
    val (newLoad, remaining) = load().loadItem(OrdnanceDef.HE45mm, 2, 10)
    remaining should be(0)
    newLoad.items should be(List(itemLoad(OrdnanceDef.HE45mm, 2)))

  test("loadOrdnance, can partially load"):
    val (newLoad, remaining) = load().loadItem(ordnanceDef(), 2, 0.15)
    remaining should be(1)
    newLoad.items should be(List(itemLoad(ordnanceDef(), 1)))

  test("loadOrdnance, fits exactly 1"):
    val (newLoad, remaining) = load().loadItem(ordnanceDef(), 2, 0.15)
    newLoad.items.map(_.count) should be(List(1.0))
    remaining should be(1.0)

  test("changeConfig, add config"):
    val lc      = loadConfig(ordnanceConfigs = List(ordnanceConfig(max = 5)))
    val changed = load().changeLoadConfig(lc)
    changed.loadConfig should be(Some(lc.toRef))
    changed.items.map(_.max) should be(List(5))

  test("changeConfig, remove config that has load"):
    val lc      = loadConfig(ordnanceConfigs = Nil)
    val changed = load(items = List(itemLoad(count = 5, max = 10))).changeLoadConfig(lc)
    changed.loadConfig should be(Some(lc.toRef))
    changed.items.map(o => (o.count, o.max)) should be(List((5, 0)))

  test("changeConfig, remove config that has no load"):
    val lc      = loadConfig(ordnanceConfigs = Nil)
    val changed = load(items = List(itemLoad(count = 0, max = 10))).changeLoadConfig(lc)
    changed.loadConfig should be(Some(lc.toRef))
    changed.items should be(Nil)

  test("changeConfig, update config"):
    val lc      = loadConfig(ordnanceConfigs = List(ordnanceConfig(max = 20)))
    val changed = load(items = List(itemLoad(count = 5, max = 10))).changeLoadConfig(lc)
    changed.loadConfig should be(Some(lc.toRef))
    changed.items.map(o => (o.count, o.max)) should be(List((5, 20)))
