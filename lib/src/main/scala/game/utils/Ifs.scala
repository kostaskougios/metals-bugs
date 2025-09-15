package game.utils

object Ifs:
  def ifMap[A](ifs: (Boolean, A => A)*): A => A =
    (a: A) =>
      ifs.foldLeft(a):
        case (a, (ifc, map)) =>
          if ifc then map(a) else a

  def ifSeq[A](c1: Boolean, v1: A, c2: Boolean, v2: A): Seq[A] =
    if c1 && c2 then Seq(v1, v2)
    else if c1 then Seq(v1)
    else if c2 then Seq(v2)
    else Nil

  def ifSeqOf1Or2[A](conditionForA1: Boolean, a1: => A, a2: A): Seq[A]         = if conditionForA1 then Seq(a1, a2) else Seq(a2)
  def ifSeqOf1SeqOr2[A](conditionForA1: Boolean, a1: => Seq[A], a2: A): Seq[A] = if conditionForA1 then a1 :+ a2 else Seq(a2)

  def ifOrElseNil[A](cond: Boolean, s: => Seq[A]): Seq[A] = if cond then s else Nil
  def if1OrElseNil[A](cond: Boolean, s: => A): Seq[A]     = if cond then List(s) else Nil

  def ?:[A, B](cond: Boolean, ifTrue: => A, ifFalse: => B): A | B = if cond then ifTrue else ifFalse
