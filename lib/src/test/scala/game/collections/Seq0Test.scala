package game.collections

import game.AbstractFunSuite

class Seq0Test extends AbstractFunSuite:
  val seq0 = SeqN.empty[Int]

  test("head"):
    an[NoSuchElementException] should be thrownBy:
      seq0.head

  test("tail"):
    an[UnsupportedOperationException] should be thrownBy:
      seq0.tail

  test("apply"):
    an[IndexOutOfBoundsException] should be thrownBy:
      seq0.apply(0)

  test("isEmpty"):
    seq0.isEmpty should be(true)

  test("map"):
    seq0.map(_ * 2) should be(seq0)

  test("filter"):
    seq0.filter(_ == 1) should be(seq0)

  test("lengthCompare"):
    seq0.lengthCompare(0) should be(0)
    seq0.lengthCompare(-1) should be(1)
    seq0.lengthCompare(1) should be(-1)
