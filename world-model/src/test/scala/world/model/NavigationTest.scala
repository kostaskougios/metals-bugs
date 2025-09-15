package world.model

import scala.language.implicitConversions

import org.scalatest.funsuite.AnyFunSuiteLike
import org.scalatest.matchers.should.Matchers.*
import world.model.MapExamples.FlatGrassWorld10x10AtHeight1
import world.model.WorldBuilders.*
import world.model.capabilities.MoveCapability

class NavigationTest extends AnyFunSuiteLike:
  def nav(tg: TroopsGame, coords: Coords, moveCap: MoveCapability = moveCapability(), navStrategy: NavStrategy = CostNavStrategy) =
    Navigation(tg, coords, moveCap, navStrategy, 1000)

  test("goes around high obstacle"):
    val map = Map3D.empty(3, 3).fill(0, 0, 3, 3, 1, HexDef.Grass) + mud((1, 2, 1)) + mud((1, 3, 1))
    val n   = nav(troopsGame(map = map), coords(1, 1, 2))
    n.navigateTo(coords(1, 1, 0)) should not be Nil

  test("goes around water"):
    val map  = Map3D.empty(3, 3).fill(0, 0, 3, 3, 1, HexDef.Grass) + water((1, 1, 1))
    val n    = nav(troopsGame(map = map), coords(1, 1, 2))
    val path = n.navigateTo(coords(1, 1, 0))
    path.find(_.to == coords(1, 1, 1)) should be(None)

  test("goes around large obstacle"):
    val map = Map3D.empty(10, 10).fill(0, 0, 9, 9, 1, HexDef.Grass).fill(2, 5, 8, 5, 1, HexDef.Water)
    val n   = nav(troopsGame(map = map), coords(5, 1, 1), moveCapability(100, 100))
    n.navigateTo(coords(5, 1, 9)) should not be Nil

  test("goes around a non passable build"):
    val n =
      nav(
        troopsGame(
          map = FlatGrassWorld10x10AtHeight1,
          diMap = designInstancesMap(designInstance(coords = (5, 1, 5), rootPartInstance = partInstance(partDef = partDef(isStaticBuilding = true))))
        ),
        coords(4, 1, 4),
        moveCapability(100, 100)
      )
    n.reachable.contains(coords(5, 1, 5)) should be(false)

  test("reachable"):
    val map      = Map3D.empty(3, 3).fill(0, 0, 3, 3, 1, HexDef.Grass) + mud((1, 2, 1)) + mud((1, 3, 1))
    val n        = nav(troopsGame(map = map), coords(1, 1, 2))
    val expected =
      (for
        x <- 0 to 3
        z <- 0 to 3
      yield coords(x, 1, z)).toSet - coords(1, 1, 1)
    n.reachable should be(expected)

  test("nav to target coords"):
    val map = Map3D.empty(3, 3).fill(0, 0, 3, 3, 1, HexDef.Grass) + water((1, 1, 1))
    val n   = nav(troopsGame(map = map), coords(1, 1, 2), navStrategy = TargetCoordsNavStrategy(playerRef(), coords(1, 1, 0)))
    n.pathExists(coords(1, 1, 0)) should be(true)
