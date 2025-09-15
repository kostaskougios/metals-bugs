package world.model

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers.*
import world.model.WorldBuilders.*

class CoordsXZTest extends AnyFunSuite:
  val cxz = coordsXZ(5, 10)
  val map = Map3D.empty(20, 20)

  test("facingFor NE"):
    cxz.facingFor(cxz.nearbyXZ.ne) should be(Direction.NE)
  test("facingFor NW"):
    cxz.facingFor(cxz.nearbyXZ.nw) should be(Direction.NW)
  test("facingFor SE"):
    cxz.facingFor(cxz.nearbyXZ.se) should be(Direction.SE)
  test("facingFor SW"):
    cxz.facingFor(cxz.nearbyXZ.sw) should be(Direction.SW)
  test("facingFor E"):
    cxz.facingFor(cxz.nearbyXZ.e) should be(Direction.E)
  test("facingFor W"):
    cxz.facingFor(cxz.nearbyXZ.w) should be(Direction.W)

  test("nearby maxDistance=2"):
    cxz.nearbyXZ(2, map) should be(cxz.nearbyXZ.toList.toSet + cxz)

  test("nearby maxDistance=3"):
    val nb       = cxz.nearbyXZ.toList
    val expected = nb.toSet ++ nb.flatMap(_.nearbyXZ.toList).toSet
    cxz.nearbyXZ(3, map) should be(expected)

  test("nearby shouldVisit"):
    cxz.nearbyXZ(2, map, _ => false) should be(Set(cxz))

  test("distance +"):
    cxz.distanceXZ(coordsXZ(6, 11)) should be(2)
  test("distance -"):
    cxz.distanceXZ(coordsXZ(4, 9)) should be(2)
