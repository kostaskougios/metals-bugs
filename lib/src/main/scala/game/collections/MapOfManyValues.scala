package game.collections

import game.model.Id
import game.model.Key

object MapOfManyValues:
  opaque type MapOfManyValues[K, V <: Id[?, ?]] = Map[K, List[V]]

  def empty[K, V <: Id[?, ?]]: MapOfManyValues[K, V]                       = Map.empty[K, List[V]].withDefault(_ => Nil)
  def fromMap[K, V <: Id[?, ?]](m: Map[K, List[V]]): MapOfManyValues[K, V] = m

  extension [K, V <: Id[?, ?]](m: MapOfManyValues[K, V])
    def apply(k: K): List[V]                                = m(k)
    def +(kv: (K, V)): MapOfManyValues[K, V]                = addOrUpdateMap(m, kv._1, kv._2)
    def |+(v: V)(using k: Key[K, V]): MapOfManyValues[K, V] = addOrUpdateMap(m, k.key(v), v)
    def |-(v: V)(using k: Key[K, V]): MapOfManyValues[K, V] = removeFromMap(m, k.key(v), v)
    def values: Iterable[List[V]]                           = m.values
    def toMap: Map[K, List[V]]                              = m
    def size: Int                                           = m.size

  private def addOrUpdateMap[K, V <: Id[?, ?]](m: MapOfManyValues[K, V], k: K, v: V): Map[K, List[V]] = m.updatedWith(k):
    case Some(l) => Some(v :: l.filterNot(_.id == v.id))
    case None    => Some(List(v))

  private def removeFromMap[K, V <: Id[?, ?]](m: MapOfManyValues[K, V], k: K, v: V): Map[K, List[V]] = m.updatedWith(k):
    case Some(l) =>
      val ul = l.filterNot(_.id == v.id)
      if ul.isEmpty then None else Some(ul)
    case None    => None
