package game.collections

import game.AbstractFunSuite

class IterableExtensionsTest extends AbstractFunSuite:
  test("toFastGroupByWithNilDefault"):
    val m = Iterable("1", "50", "51", "9").toFastGroupByWithNilDefault(_.substring(0, 1).toInt)
    m(1) should be(List("1"))
    m(5) should be(List("51", "50"))
    m(9) should be(List("9"))
    m.get(11) should be(None)

  test("toFastGroupByWithMapValuesWithNilDefault"):
    val m = Iterable("1", "50", "51", "9").toFastGroupByWithMapValuesWithNilDefault(_.substring(0, 1).toInt, _.toInt)
    m(1) should be(List(1))
    m(5) should be(List(51, 50))
    m(9) should be(List(9))
    m.get(11) should be(None)
