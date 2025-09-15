package game.collections

object FastList:
  def listOf[A](i1: A): List[A] =
    i1 :: Nil

  def listOf[A](i1: A, i2: A): List[A] =
    i1 :: i2 :: Nil

  def listOf[A](i1: A, i2: A, i3: A): List[A] =
    i1 :: i2 :: i3 :: Nil

  def listOf[A](i1: A, i2: A, i3: A, i4: A): List[A] =
    i1 :: i2 :: i3 :: i4 :: Nil

  def listOf[A](i1: A, i2: A, i3: A, i4: A, i5: A): List[A] =
    i1 :: i2 :: i3 :: i4 :: i5 :: Nil

  def listOf[A](i1: A, i2: A, i3: A, i4: A, i5: A, i6: A): List[A] =
    i1 :: i2 :: i3 :: i4 :: i5 :: i6 :: Nil

  def listOfNotNull[A](i1: A): List[A] =
    if i1 == null then Nil else i1 :: Nil

extension [A](l: List[A])
  def prependOption(o: Option[A]): List[A] =
    if o.isEmpty then l else o.get :: l

  def prependOption[B](o: Option[B], f: B => A): List[A] =
    if o.isEmpty then l else f(o.get) :: l

  def prependIf(condition: Boolean, item: A): List[A] =
    if condition then item :: l else l

  def prependIfLazy(condition: Boolean, item: => A): List[A] =
    if condition then item :: l else l
