package game.collections

trait SeqN[+A] extends Seq[A]

object SeqN:
  private val Empty = Seq0[Nothing]()
  def empty[A]      = Empty.asInstanceOf[SeqN[A]]

  def apply[A](a1: A): SeqN[A]               = Seq1(a1)
  def apply[A](a1: A, a2: A): SeqN[A]        = Seq2(a1, a2)
  def apply[A](a1: A, a2: A, a3: A): SeqN[A] = Seq3(a1, a2, a3)

  def create[A](o1: Option[A]): SeqN[A] =
    if o1.isEmpty then empty else Seq1(o1.get)

  def create[A](o1: Option[A], o2: Option[A]): SeqN[A] =
    if o1.isEmpty then create(o2) else if o2.isEmpty then create(o1) else Seq2(o1.get, o2.get)

  def createIf[A](condition: Boolean, item: A): SeqN[A] =
    if condition then Seq1(item) else empty

  def conditional[A](a1: A)(pred: A => Boolean): SeqN[A] =
    if pred(a1) then Seq1(a1) else empty

  def conditional[A](a1: A, a2: A, b1: Boolean, b2: Boolean): SeqN[A] =
    if b1 && b2 then Seq2(a1, a2) else if b1 then Seq1(a1) else if b2 then Seq1(a2) else empty

  def conditional[A](a1: A, a2: A)(pred: A => Boolean): SeqN[A] =
    conditional(a1, a2, pred(a1), pred(a2))

  def conditional[A](a1: A, a2: A, a3: A, b1: Boolean, b2: Boolean, b3: Boolean): SeqN[A] =
    if b1 && b2 && b3 then Seq3(a1, a2, a3)
    else if !b1 then conditional(a2, a3, b2, b3)
    else if !b2 then conditional(a1, a3, b1, b3)
    else conditional(a1, a2, b1, b2)

  def conditional[A](a1: A, a2: A, a3: A)(pred: A => Boolean): SeqN[A] =
    conditional(a1, a2, a3, pred(a1), pred(a2), pred(a3))
