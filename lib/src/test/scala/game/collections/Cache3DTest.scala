package game.collections

import game.AbstractFunSuite

class Cache3DTest extends AbstractFunSuite:
  test("get in bounds of y-array"):
    var factoryCalled = 0
    val cache         = Cache3D[String](100, 50, 20, 10): (x, y, z) =>
      factoryCalled += 1
      s"$x,$y,$z"

    cache(5, 6, 7) should be("5,6,7")
    cache(5, 6, 7) should be("5,6,7")
    cache(5, 6, 7) should be("5,6,7")
    factoryCalled should be(1)

  test("get in bounds of y-array, y negative"):
    var factoryCalled = 0
    val cache         = Cache3D[String](100, 50, 20, 10): (x, y, z) =>
      factoryCalled += 1
      s"$x,$y,$z"

    cache(5, -6, 7) should be("5,-6,7")
    cache(5, -6, 7) should be("5,-6,7")
    cache(5, -6, 7) should be("5,-6,7")
    factoryCalled should be(1)

  test("get in bounds of y-intmap"):
    var factoryCalled = 0
    val cache         = Cache3D[String](100, 50, 20, 10): (x, y, z) =>
      factoryCalled += 1
      s"$x,$y,$z"

    cache(5, 16, 7) should be("5,16,7")
    cache(5, 16, 7) should be("5,16,7")
    cache(5, 16, 7) should be("5,16,7")
    factoryCalled should be(1)

  test("get in bounds of y-intmap, y negative"):
    var factoryCalled = 0
    val cache         = Cache3D[String](100, 50, 20, 10): (x, y, z) =>
      factoryCalled += 1
      s"$x,$y,$z"

    cache(5, -16, 7) should be("5,-16,7")
    cache(5, -16, 7) should be("5,-16,7")
    cache(5, -16, 7) should be("5,-16,7")
    factoryCalled should be(1)
