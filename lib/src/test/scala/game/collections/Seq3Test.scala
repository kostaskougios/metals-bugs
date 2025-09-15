package game.collections

import game.AbstractFunSuite

class Seq3Test extends AbstractFunSuite:
  val seq3 = Seq3(50, 60, 70)

  test("apply"):
    seq3.apply(0) should be(50)
    seq3.apply(1) should be(60)
    seq3.apply(2) should be(70)

  test("head"):
    seq3.head should be(50)

  test("tail"):
    seq3.tail should be(Seq2(60, 70))
    seq3.tail.getClass should be(classOf[Seq2[Int]])

  test("isEmpty"):
    seq3.isEmpty should be(false)

  test("lengthCompare"):
    seq3.lengthCompare(3) should be(0)
    seq3.lengthCompare(2) should be > 0
    seq3.lengthCompare(1) should be > 0
    seq3.lengthCompare(4) should be < 0
    seq3.lengthCompare(5) should be < 0

  test("foreach"):
    var sum = 0
    seq3.foreach(x => sum += x)
    sum should be(180)

  test("map"):
    seq3.map(_.toString) should be(Seq3("50", "60", "70"))
    seq3.map(_.toString).getClass should be(classOf[Seq3[String]])

  test("apply negative"):
    an[IndexOutOfBoundsException] should be thrownBy:
      seq3.apply(3)

  test("iterator"):
    val it = seq3.iterator
    it.hasNext should be(true)
    it.next() should be(50)
    it.hasNext should be(true)
    it.next() should be(60)
    it.hasNext should be(true)
    it.next() should be(70)

    it.hasNext should be(false)
    an[NoSuchElementException] should be thrownBy:
      it.next()

    seq3.iterator.toList should be(List(50, 60, 70))

  test("iterator toSeq"):
    val seq = seq3.iterator.toSeq
    seq should be(seq3)
    seq.getClass should be(classOf[Seq3[Int]])

  test("iterator.next().toSeq")
  val it = seq3.iterator
  it.next()
  val s  = it.toSeq
  s should be(Seq2(60, 70))
  s.getClass should be(classOf[Seq2[Int]])

  test("size/length"):
    seq3.size should be(3)

  test(":+"):
    val l = seq3 :+ 5
    l should be(Seq(50, 60, 70, 5))

  test("+:"):
    val l = 5 +: seq3
    l should be(Seq(5, 50, 60, 70))
