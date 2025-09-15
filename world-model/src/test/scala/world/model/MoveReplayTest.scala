package world.model

import scala.language.implicitConversions

import game.AbstractFunSuite
import world.model.MapExamples.FlatGrassWorld10x10AtHeight1
import world.model.MoveExample1.TankDesignInstance1Moves10Offroad10OnRoad
import world.model.WorldBuilders.*

class MoveReplayTest extends AbstractFunSuite:
  val moveReplay = MoveReplay()
  val Map        = FlatGrassWorld10x10AtHeight1
  val MovingTank =
    TankDesignInstance1Moves10Offroad10OnRoad
      .withCoords(1, 1, 1)
      .withMovements(List(movement((1, 1, 3), 0.2), movement((1, 1, 2), 0.1), movement((1, 1, 1), 0)))

  test("moves over time"):
    val tg = troopsGame(
      map = Map,
      diMap = designInstancesMap(
        MovingTank
      )
    )
    val u1 = replay(tg)
    u1.diMap(1).coords should be(coords(1, 1, 3))

  test("moves over occupied hex"):
    val tg  = troopsGame(
      map = Map,
      diMap = designInstancesMap(
        MovingTank,
        designInstance(2, coords = (1, 1, 2))
      )
    )
    val utg = replay(tg)
    utg.diMap(1, 1, 2).head.id should be(2)
    utg.diMap(1).coords should be(coords(1, 1, 3))

  test("moves over occupied hex if di at hex is destroyed"):
    val tg  = troopsGame(
      map = Map,
      diMap = designInstancesMap(
        MovingTank,
        designInstance(2, coords = (1, 1, 2), rootPartInstance = partInstance(damage = 1))
      )
    )
    val utg = replay(tg)
    utg.diMap(1, 1, 2).map(_.id) should be(List(2))
    utg.diMap(1).coords should be(coords(1, 1, 3))

  def replay(tg: TroopsGame): TroopsGame =
    (0 to 1000).foldLeft(tg): (tg, _) =>
      moveReplay.calcFrame(tg, ReplayCache(tg))
