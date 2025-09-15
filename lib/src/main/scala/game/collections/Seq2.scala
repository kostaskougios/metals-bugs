package game.collections

import java.util.NoSuchElementException

case class Seq2[A](a1: A, a2: A) extends SeqN[A]:
  override def apply(i: Int): A =
    i match
      case 0 => a1
      case 1 => a2
      case _ => throw IndexOutOfBoundsException(s"only 1 element contained but tried to access $i")

  override def head = a1
  override def tail = Seq1(a2)

  override def foreach[U](f: A => U): Unit =
    f(a1)
    f(a2)

  override def map[B](f: A => B) = Seq2(f(a1), f(a2))

  override def filter(pred: A => Boolean) = SeqN.conditional(a1, a2)(pred)

  override def length: Int = 2

  override def lengthCompare(len: Int) = 2 - len

  override def isEmpty = false

  override def appended[B >: A](elem: B) = Seq3(a1, a2, elem)

  override def prepended[B >: A](elem: B) = Seq3(elem, a1, a2)

  override def appendedAll[B >: A](suffix: IterableOnce[B]): Seq[B] =
    suffix match
      case Seq1(a) => Seq3(a1, a2, a)
      case _       => throw new IllegalArgumentException(s"can't appendAll for suffix of ${suffix.getClass}")

  override def iterator: Iterator[A] = new Iterator[A]:
    private var i = 0

    override def toSeq =
      val r = i match
        case 0 => Seq2.this
        case 1 => Seq1(a2)
        case _ => SeqN.empty
      i = 100 // consumed
      r

    override def hasNext = i < 2
    override def next()  =
      i += 1
      i match
        case 1 => a1
        case 2 => a2
        case _ => throw NoSuchElementException()
