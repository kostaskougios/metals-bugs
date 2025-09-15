package game.model

import game.AbstractFunSuite

class IdTest extends AbstractFunSuite:
  case class C(id: Int) extends Id[Int, C]

  test("iterable =id= positive"):
    (Seq(C(1)) `=id=` Seq(C(1))) should be(true)

  test("iterable =id= negative"):
    (Seq(C(1)) `=id=` Seq(C(2))) should be(false)

  test("iterable =id= negative due to empty collection"):
    (Seq(C(1)) `=id=` Nil) should be(false)

  test("iterable !=id= positive"):
    (Seq(C(1)) `!=id=` Seq(C(2))) should be(true)

  test("iterable !=id= negative"):
    (Seq(C(1)) `!=id=` Seq(C(1))) should be(false)
