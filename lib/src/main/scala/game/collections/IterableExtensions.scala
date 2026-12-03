package game.collections

import scala.collection.mutable

extension [A](iter: Iterable[A])
  def toFastGroupByWithNilDefault[ID](f: A => ID): mutable.Map[ID, List[A]]                                 =
    val m  = mutable.Map.empty[ID, List[A]].withDefault(_ => Nil)
    val it = iter.iterator
    while it.hasNext do
      val a  = it.next()
      val id = f(a)
      val l  = m(id)
      m += id -> (a :: l)
    m
  def toFastGroupByWithMapValuesWithNilDefault[ID, B](f: A => ID, mapper: A => B): mutable.Map[ID, List[B]] =
    val m  = mutable.Map.empty[ID, List[B]].withDefault(_ => Nil)
    val it = iter.iterator
    while it.hasNext do
      val a  = it.next()
      val id = f(a)
      val l  = m(id)
      m += id -> (mapper(a) :: l)
    m
