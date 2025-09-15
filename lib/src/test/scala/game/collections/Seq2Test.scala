package game.collections

import game.AbstractFunSuite

class Seq2Test extends AbstractFunSuite:
  val seq2 = Seq2(50, 60)

  test("apply"):
    seq2.apply(0) should be(50)
    seq2.apply(1) should be(60)

  test("head"):
    seq2.head should be(50)
  test("tail"):
    seq2.tail should be(Seq1(60))
    seq2.tail.getClass should be(classOf[Seq1[Int]])

  test("isEmpty"):
    seq2.isEmpty should be(false)

  test("lengthCompare"):
    seq2.lengthCompare(2) should be(0)
    seq2.lengthCompare(1) should be > 0
    seq2.lengthCompare(0) should be > 0
    seq2.lengthCompare(3) should be < 0
    seq2.lengthCompare(4) should be < 0

  test("foreach"):
    var sum = 0
    seq2.foreach(x => sum += x)
    sum should be(110)

  test("map"):
    seq2.map(_.toString) should be(Seq2("50", "60"))
    seq2.map(_.toString).getClass should be(classOf[Seq2[String]])

  test("apply negative"):
    an[IndexOutOfBoundsException] should be thrownBy:
      seq2.apply(2)

  test("iterator"):
    val it = seq2.iterator
    it.hasNext should be(true)
    it.next() should be(50)
    it.hasNext should be(true)
    it.next() should be(60)
    it.hasNext should be(false)
    an[NoSuchElementException] should be thrownBy:
      it.next()

    seq2.iterator.toList should be(List(50, 60))

  test("iterator toSeq"):
    val seq = seq2.iterator.toSeq
    seq should be(seq2)
    seq.getClass should be(classOf[Seq2[Int]])

  test("iterator.next().toSeq")
  val it = seq2.iterator
  it.next()
  val s  = it.toSeq
  s should be(Seq1(60))
  s.getClass should be(classOf[Seq1[Int]])

  test("size/length"):
    seq2.size should be(2)

  test(":+"):
    val l = seq2 :+ 5
    l should be(Seq3(50, 60, 5))
    l.getClass should be(classOf[Seq3[Int]])

  test("+:"):
    val l = 5 +: seq2
    l should be(Seq3(5, 50, 60))
    l.getClass should be(classOf[Seq3[Int]])
