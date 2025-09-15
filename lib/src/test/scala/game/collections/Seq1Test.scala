package game.collections

import game.AbstractFunSuite

class Seq1Test extends AbstractFunSuite:
  val seq1 = Seq1(50)

  test("apply"):
    seq1.apply(0) should be(50)

  test("head"):
    seq1.head should be(50)
  test("tail"):
    seq1.tail should be(Nil)

  test("isEmpty"):
    seq1.isEmpty should be(false)

  test("lengthCompare"):
    seq1.lengthCompare(1) should be(0)
    seq1.lengthCompare(0) should be > 0
    seq1.lengthCompare(-1) should be > 0
    seq1.lengthCompare(2) should be < 0
    seq1.lengthCompare(3) should be < 0

  test("foreach"):
    var sum = 0
    seq1.foreach(x => sum += x)
    sum should be(50)
  test("map"):
    seq1.map(_.toString) should be(Seq1("50"))
    seq1.map(_.toString).getClass should be(classOf[Seq1[String]])

  test("apply negative"):
    an[IndexOutOfBoundsException] should be thrownBy:
      seq1.apply(1)

  test("iterator"):
    val it = seq1.iterator
    it.hasNext should be(true)
    it.next() should be(50)
    it.hasNext should be(false)
    an[NoSuchElementException] should be thrownBy:
      it.next()

    seq1.iterator.toList should be(List(50))

  test("iterator toSeq"):
    val seq = seq1.iterator.toSeq
    seq should be(seq1)
    seq.getClass should be(classOf[Seq1[Int]])

  test("iterator.next().toSeq")
  val it = seq1.iterator
  it.next()
  it.toSeq should be(Nil)

  test("size/length"):
    seq1.size should be(1)

  test(":+"):
    val l = seq1 :+ 5
    l should be(Seq2(50, 5))
    l.getClass should be(classOf[Seq2[Int]])

  test("+:"):
    val l = 5 +: seq1
    l should be(Seq2(5, 50))
    l.getClass should be(classOf[Seq2[Int]])
