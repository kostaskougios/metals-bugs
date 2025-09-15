package world.generator

import scala.annotation.unused
import scala.language.implicitConversions

import org.scalatest.funsuite.AnyFunSuiteLike
import org.scalatest.matchers.should.Matchers.*
import world.model.*
import world.model.WorldBuilders.hex
import world.model.WorldBuilders.water

class MapGeneratorTest extends AnyFunSuiteLike:

  def testZStep(x: Int, z: Int, @unused yStep: Int, @unused rg: RandomNumberGenerator): Int = x + z + 1
  val mg                                                                                    = new MapGenerator(10, 10, 10, MapGeneratorConfig(), testZStep)
  val grassMap10x10                                                                         = Map3D.empty(10, 10).fill(0, 0, 10, 10, 0, HexDef.Grass)

  test("interpolate"):
    val interpolated = mg.interpolate(Seq((1, 5), (3, 8), (5, 6)))
    interpolated should be(Seq((1, 5), (2, 6), (3, 8), (4, 7), (5, 6)))

  test("interpolateOnX"):
    val interpolated = mg.interpolateOnX(
      Seq(
        Coords(1, 5, 0),
        Coords(1, 8, 3),
        Coords(1, 10, 5)
      )
    )
    interpolated should be(
      Seq(
        Coords(1, 5, 0),
        Coords(1, 6, 1),
        Coords(1, 7, 2),
        Coords(1, 8, 3),
        Coords(1, 9, 4),
        Coords(1, 10, 5)
      )
    )

  test("interpolateOnY"):
    val interpolated = mg.interpolateOnZ(
      Seq(
        Coords(0, 5, 1),
        Coords(3, 8, 1),
        Coords(5, 10, 1)
      )
    )
    interpolated should be(
      Seq(
        Coords(0, 5, 1),
        Coords(1, 6, 1),
        Coords(2, 7, 1),
        Coords(3, 8, 1),
        Coords(4, 9, 1),
        Coords(5, 10, 1)
      )
    )

  test("createSeed"):
    val mg = new MapGenerator(6, 3, 3, MapGeneratorConfig(yStep = 10), testZStep)
    mg.createSeed(mg.createMapSeed) should be(
      Seq(
        Coords(0, 1, 0),
        Coords(0, 2, 3),
        Coords(3, 4, 0),
        Coords(3, 8, 3),
        Coords(6, 7, 0),
        Coords(6, 14, 3)
      )
    )

  test("createSeas"):
    val around1 = CoordsXZ(2, 2).nearbyXZ.toList.map(_.andY(1))
    val m       = Map3D.empty(5, 5) + hex((2, 0, 2), HexDef.Mud) ++ around1.map(c => hex(c, HexDef.Mud))
    val nm      = mg.dropSeaAt(Seq(Coords(2, 1, 2)), m, -100)
    nm(2, 1, 2) should be(hex((2, 1, 2), HexDef.Water))
    around1.map(nm.apply).distinct should be(around1.map(c => hex(c, HexDef.Mud)))

  test("createSeas fills area with water"):
    val around1 = CoordsXZ(2, 2).nearbyXZ.toList.map(_.andY(1))
    val m       =
      Map3D.empty(5, 5).fill(0, 0, 5, 5, 0, HexDef.Mud).fill(0, 0, 5, 5, 1, HexDef.Mud) - Coords(2, 1, 2) -- around1
    val nm      = mg.dropSeaAt(Seq(Coords(2, 1, 2)), m, -100)
    nm(2, 1, 2) should be(water((2, 1, 2)))
    around1.map(nm.apply).distinct should be(around1.map(c => hex(c, HexDef.Water)))

  test("createResources creates iron resources"):
    val resources = mg
      .createResources(grassMap10x10)
      .resourcesPerXZ
      .values
      .flatten
      .collect:
        case i: Iron => i
    resources.nonEmpty should be(true)
