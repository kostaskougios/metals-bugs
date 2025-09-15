package game.model
import scala.collection.mutable

trait Children[A <: Children[A]]:
  this: A =>
  def children: Seq[A]

  private def childrenDeepFast(b: mutable.Builder[A, List[A]]): Unit =
    b ++= children
    children.foreach: c =>
      c.childrenDeepFast(b)

  def childrenDeep: List[A] =
    val b = List.newBuilder[A]
    childrenDeepFast(b)
    b.result()

  def thisAndChildrenDeep: List[A] =
    this :: childrenDeep

  private def thisAndChildrenDeepFilteredFast(b: mutable.Builder[A, List[A]], filter: A => Boolean): Unit =
    if filter(this) then
      b += this
      children.foreach: c =>
        c.thisAndChildrenDeepFilteredFast(b, filter)

  def thisAndChildrenDeepFiltered(filter: A => Boolean): List[A] =
    if filter(this) then
      val b = List.newBuilder[A]
      thisAndChildrenDeepFilteredFast(b, filter)
      b.result()
    else Nil

  def withChildren(children: Seq[A]): A
