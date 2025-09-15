package game.collections

import java.util.NoSuchElementException

class Seq0[A] extends SeqN[A]:
  override def apply(i: Int): A = throw IndexOutOfBoundsException("empty seq")

  override def head = throw NoSuchElementException()
  override def tail = throw UnsupportedOperationException()

  override def foreach[U](f: A => U): Unit = ()
  override def map[B](f: A => B)           = this.asInstanceOf[Seq0[B]]
  override def filter(pred: A => Boolean)  = this
  override def length: Int                 = 0

  override def lengthCompare(len: Int) = -len

  override def isEmpty = true

  override def appended[B >: A](elem: B) = Seq1(elem)

  override def prepended[B >: A](elem: B) = Seq1(elem)

  override def appendedAll[B >: A](suffix: IterableOnce[B]): Seq[B] =
    suffix match
      case _: Seq0[_]            => this
      case s: Seq1[B] @unchecked => s
      case _                     => throw new IllegalArgumentException(s"can't appendAll for suffix of ${suffix.getClass}")

  override def iterator: Iterator[A] = Iterator.empty
