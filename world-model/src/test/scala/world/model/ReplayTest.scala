//package world.model
//
//import game.AbstractFunSuite
//import world.generator.RecordingRandomNumberGenerator
//import world.model.WorldBuilders.*
//
//import scala.language.implicitConversions
//
//import MapExamples.*
//import MoveExample1.*
//
//class ReplayTest extends AbstractFunSuite:
//  val rng = RecordingRandomNumberGenerator()
//  scope:
//    val movements = List(movement((5, 1, 5), 0), movement((6, 1, 5), 0.1), movement((7, 1, 5), 0.2)).reverse
//    val di        = TankDesignInstance1Moves10Offroad10OnRoad.move(movements).withCoords(5, 1, 5)
//    val diMap     = designInstancesMap(di)
//    val tg        = troopsGame(map = FlatGrassWorld10x10AtHeight1, diMap = diMap)
//    val replay    = Replay(tg, rng)
//    val state     = replay.calcStates
//
//    test("move updates di map"):
//      state(ReplayTime.End).diMap(7, 1, 5).head.id should be(di.id)
//
//    test("worldStateAt(0)"):
//      val s = state(ReplayTime.Start)
//      s.diMap(5, 1, 5).head.id should be(di.id)
//
//    test("worldStateAt(0.1)"):
//      val s = state(ReplayTime(100))
//      s.diMap(6, 1, 5).head.id should be(di.id)
//
//  scope:
//    val movements1 = List(movement((5, 1, 5), 0), movement((6, 1, 5), 0.1), movement((7, 1, 5), 0.2)).reverse
//    val movements2 = List(movement((6, 1, 6), 0), movement((6, 1, 5), 0.1), movement((7, 1, 5), 0.2)).reverse
//    val di1        = TankDesignInstance1Moves10Offroad10OnRoad.move(movements1).withCoords(5, 1, 5)
//    val di2        = TankDesignInstance2Moves10Offroad10OnRoad.move(movements2).withCoords(6, 1, 6)
//    val diMap      = designInstancesMap(di1, di2)
//    val replay     = Replay(troopsGame(map = FlatGrassWorld10x10AtHeight1, diMap = diMap), rng)
//    val state      = replay.calcStates
//    test("overlapping moves"):
//      state(ReplayTime.End).diMap(7, 1, 5).map(_.id).toSet should be(Set(di1.id, di2.id))
//
//    test("2 DIs on same hex during move?"):
//      state(ReplayTime(110)).diMap((6, 1, 5))
