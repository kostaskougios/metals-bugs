package game.collections

import java.util.NoSuchElementException

case class Seq1[A](a: A) extends SeqN[A]:
  override def apply(i: Int): A = if i == 0 then a else throw IndexOutOfBoundsException(s"only 1 element contained but tried to access $i")

  override def head = a
  override def tail = Nil

  override def foreach[U](f: A => U): Unit = f(a)
  override def map[B](f: A => B)           = Seq1(f(a))
  override def filter(pred: A => Boolean)  = SeqN.conditional(a)(pred)
  override def length: Int                 = 1

  override def lengthCompare(len: Int) = 1 - len

  override def isEmpty = false

  override def appended[B >: A](elem: B) = Seq2(a, elem)

  override def prepended[B >: A](elem: B) = Seq2(elem, a)

  override def appendedAll[B >: A](suffix: IterableOnce[B]): Seq[B] =
    suffix match
      case _: Seq0[_] => this
      case Seq1(a1)   => Seq2(a, a1)
      case Nil        => this
      case _          => throw new IllegalArgumentException(s"can't appendAll for suffix of ${suffix.getClass}")

  override def iterator: Iterator[A] = new Iterator[A]:
    private var i        = 0
    override def toSeq   =
      val r = if i == 0 then Seq1.this else SeqN.empty
      i = 100 // consumed
      r
    override def hasNext = i == 0
    override def next()  =
      if i == 0 then
        i += 1
        a
      else throw NoSuchElementException()
