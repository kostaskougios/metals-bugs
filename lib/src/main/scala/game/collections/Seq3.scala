package game.collections

import java.util.NoSuchElementException

case class Seq3[A](a1: A, a2: A, a3: A) extends SeqN[A]:
  override def apply(i: Int): A =
    i match
      case 0 => a1
      case 1 => a2
      case 2 => a3
      case _ => throw IndexOutOfBoundsException(s"only 1 element contained but tried to access $i")

  override def head = a1

  override def tail = Seq2(a2, a3)

  override def foreach[U](f: A => U): Unit =
    f(a1)
    f(a2)
    f(a3)

  override def map[B](f: A => B) = Seq3(f(a1), f(a2), f(a3))

  override def filter(pred: A => Boolean) = SeqN.conditional(a1, a2, a3)(pred)

  override def length: Int = 3

  override def lengthCompare(len: Int) = 3 - len

  override def isEmpty = false

  override def appended[B >: A](elem: B) = a1 :: a2 :: a3 :: elem :: Nil

  override def prepended[B >: A](elem: B) = elem :: a1 :: a2 :: a3 :: Nil

  override def appendedAll[B >: A](suffix: IterableOnce[B]): Seq[B] =
    suffix match
      case _: Seq0[_] => this
      case _          =>
        throw new IllegalArgumentException(s"can't appendAll for suffix of ${suffix.getClass}")

  override def iterator: Iterator[A] = new Iterator[A]:
    private var i = 0

    override def toSeq =
      val r = i match
        case 0 => Seq3.this
        case 1 => Seq2(a2, a3)
        case 2 => Seq1(a3)
        case _ => Nil
      i = 100 // consumed
      r

    override def hasNext = i < 3

    override def next() =
      i += 1
      i match
        case 1 => a1
        case 2 => a2
        case 3 => a3
        case _ => throw NoSuchElementException()
