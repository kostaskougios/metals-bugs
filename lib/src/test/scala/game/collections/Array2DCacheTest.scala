package game.collections
import game.AbstractFunSuite

class Array2DCacheTest extends AbstractFunSuite:
  test("manuallyPopulate retrieve default on empty array"):
    val a = Array2DCache.manuallyPopulate[String]("default")
    a(2, 4) should be("default")

  test("manuallyPopulate retrieve default on empty y array"):
    val a = Array2DCache.manuallyPopulate[String]("default")
    a.add(2, 1, "2-1")
    a(2, 4) should be("default")

  test("manuallyPopulate retrieve value"):
    val a = Array2DCache.manuallyPopulate[String]("default")
    a.add(2, 1, "2-1")
    a(2, 1) should be("2-1")

  test("manuallyPopulate full numeric ranges test"):
    val a = Array2DCache.manuallyPopulate[String]("default")
    for
      x <- 0 to 10
      y <- 0 to 10
    do
      a(x, y) should be("default")
      a.add(x, y, s"$x,$y")
    for
      x <- 0 to 10
      y <- 0 to 10
    do a(x, y) should be(s"$x,$y")

  test("manuallyPopulateAllowingNegativeXY retrieve default on empty array with minus x"):
    val a = Array2DCache.manuallyPopulateAllowingNegativeXY[String]("default")
    a(-2, 4) should be("default")

  test("manuallyPopulateAllowingNegativeXY retrieve default on empty array with minus y"):
    val a = Array2DCache.manuallyPopulateAllowingNegativeXY[String]("default")
    a(2, -4) should be("default")

  test("manuallyPopulateAllowingNegativeXY retrieve default on empty array with minus x,y"):
    val a = Array2DCache.manuallyPopulateAllowingNegativeXY[String]("default")
    a(-2, -4) should be("default")

  test("manuallyPopulateAllowingNegativeXY retrieve value with minus x"):
    val a = Array2DCache.manuallyPopulateAllowingNegativeXY[String]("default")
    a.add(-2, 4, "-2,4")
    a.add(2, 4, "2,4")
    a(-2, 4) should be("-2,4")
    a(2, 4) should be("2,4")

  test("manuallyPopulateAllowingNegativeXY retrieve value with minus y"):
    val a = Array2DCache.manuallyPopulateAllowingNegativeXY[String]("default")
    a.add(2, -4, "2,-4")
    a.add(2, 4, "2,4")
    a(2, -4) should be("2,-4")
    a(2, 4) should be("2,4")

  test("manuallyPopulateAllowingNegativeXY retrieve value with minus x,y"):
    val a = Array2DCache.manuallyPopulateAllowingNegativeXY[String]("default")
    a.add(-2, -4, "-2,-4")
    a.add(2, 4, "2,4")
    a(-2, -4) should be("-2,-4")
    a(2, 4) should be("2,4")

  test("manuallyPopulateAllowingNegativeXY full numeric ranges test"):
    val a = Array2DCache.manuallyPopulateAllowingNegativeXY[String]("default")
    for
      x <- -10 to 10
      y <- -10 to 10
    do
      a(x, y) should be("default")
      a.add(x, y, s"$x,$y")
    for
      x <- -10 to 10
      y <- -10 to 10
    do a(x, y) should be(s"$x,$y")
