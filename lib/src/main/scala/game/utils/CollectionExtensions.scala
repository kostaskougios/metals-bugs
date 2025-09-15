package game.utils

import scala.collection.mutable

extension [A](s: IterableOnce[A])
  def toMapFast[K](hashMapSz: Int)(keyF: A => K): mutable.Map[K, A] =
    val m = new mutable.HashMap[K, A](hashMapSz, mutable.HashMap.defaultLoadFactor)
    s match
      case l: List[A] =>
        l.foreach: a =>
          m(keyF(a)) = a
      case _          =>
        val it = s.iterator
        while it.hasNext do
          val a = it.next()
          m(keyF(a)) = a
    m

  def toSetFast[K](hashSetSz: Int)(keyF: A => K): mutable.Set[K] =
    val m = new mutable.HashSet[K](hashSetSz, mutable.HashSet.defaultLoadFactor)
    s match
      case l: List[A] =>
        l.foreach: a =>
          m += keyF(a)
      case _          =>
        val it = s.iterator
        while it.hasNext do
          val a = it.next()
          m += keyF(a)
    m
