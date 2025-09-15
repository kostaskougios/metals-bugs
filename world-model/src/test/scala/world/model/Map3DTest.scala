package world.model

import scala.language.implicitConversions

import org.scalatest.funsuite.AnyFunSuiteLike
import org.scalatest.matchers.should.Matchers.*
import world.model.WorldBuilders.*

class Map3DTest extends AnyFunSuiteLike:
  val Empty = Map3D.empty(100, 100)

  test("get on undefined coords"):
    Empty.apply(5, 6, 7) should be(Hex.Undefined)

  test("adds"):
    val m = Empty + water((5, 10, 15))
    m(5, 10, 15) should be(water((5, 10, 15)))

  test("equals positive"):
    Empty + water((5, 10, 15)) should be(Empty + water((5, 10, 15)))

  test("immutable"):
    val m1 = Empty + water((5, 10, 15))
    m1 + water((1, 2, 3))
    m1((1, 2, 3)) should be(Hex.Undefined)

  test("equals negative"):
    Empty + water((5, 10, 15)) should not be (Empty + water((1, 2, 3)))

  test("hashCode positive"):
    (Empty + water((5, 10, 15))).hashCode should be((Empty + water((5, 10, 15))).hashCode)

  test("hashCode negative"):
    (Empty + water((5, 10, 15))).hashCode should not be (Empty + water((1, 2, 3))).hashCode

  test("isHexAtCoordsAndNotBlockedByAHexAboveIt positive"):
    Empty.fill(1, 1, 2, 2, 5, HexDef.Grass).isHexAtCoordsNavigableAndNotBlockedByAHexAboveIt(Coords(1, 5, 1)) should be(true)

  test("isHexAtCoordsAndNotBlockedByAHexAboveIt negative"):
    Empty.fill(1, 1, 2, 2, 5, HexDef.Grass).fill(1, 1, 2, 2, 6, HexDef.Grass).isHexAtCoordsNavigableAndNotBlockedByAHexAboveIt(Coords(1, 5, 1)) should be(false)

  test("findContinuousHexesInZ merges continuous hexes"):
    val m      = Empty + mud(coords(1, 5, 1)) + mud(coords(1, 4, 1)) + mud(coords(1, 6, 1)) + grass(coords(1, 7, 1))
    val cHexes = m.findContinuousHexesInY(1, 1)
    cHexes should be(
      Seq(
        ContinuousHex(6, 3, mud(coords(1, 6, 1))),
        ContinuousHex(7, 1, grass(coords(1, 7, 1)))
      )
    )

  test("findContinuousHexesInZ non continuous z"):
    val m      = Empty + mud(coords(1, 5, 1)) + mud(coords(1, 4, 1)) + mud(coords(1, 6, 1)) + grass(coords(1, 8, 1)) + grass(coords(1, 9, 1))
    val cHexes = m.findContinuousHexesInY(1, 1)
    cHexes should be(
      Seq(
        ContinuousHex(6, 3, mud(coords(1, 6, 1))),
        ContinuousHex(9, 2, grass(coords(1, 9, 1)))
      )
    )
