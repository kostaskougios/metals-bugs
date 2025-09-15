package org.easygame.util

import scala.collection.mutable
import scala.math.abs

import game.utils.Statistics
import org.easygame.view.MiProp
import org.easygame.view.MiPropType
import org.easygame.view.RenderNode

case class Diff[A](added: List[A], removed: List[A], existing: List[OldNew[A]]):
  def isEmpty: Boolean = added.isEmpty && removed.isEmpty && existing.isEmpty
  def size: Int        = added.size + removed.size + existing.size

  def statistics(name: String): Unit =
    Statistics.inc(s"$name.added", added.size)
    Statistics.inc(s"$name.removed", removed.size)
    Statistics.inc(s"$name.existing", existing.size)
    for a <- added do Statistics.inc(s"$name.added.${a.getClass.getSimpleName}")
    for a <- removed do Statistics.inc(s"$name.removed.${a.getClass.getSimpleName}")
    for e <- existing do Statistics.inc(s"$name.existing.${e.newValue.getClass.getSimpleName}")

case class PropDiff(added: List[MiProp], removed: List[MiProp], updated: List[MiProp]):
  def isEmpty: Boolean = added.isEmpty && removed.isEmpty && updated.isEmpty

object PropDiff:
  val Empty = PropDiff(Nil, Nil, Nil)

object Diff:
  val Empty    = Diff(Nil, Nil, Nil)
  def empty[A] = Empty.asInstanceOf[Diff[A]]

  val EmptyPropDiff = PropDiff(Nil, Nil, Nil)

  private val PTL = MiPropType.values.length
  // use "equals" instead of "==" below to avoid BoxesRunTime.equals2()
  private inline def diffProps2Plus(
      oldItems: List[MiProp],
      newItems: List[MiProp]
  ): PropDiff =
    // for newly added / existing, we care about the order, so we will use a seq builder to create the collection
    val addedBuilder    = List.newBuilder[MiProp]
    val existingBuilder = List.newBuilder[MiProp]
    // for removed and existing, we don't care about the order
    var removedBuilder  = List.empty[MiProp]

    val newItemsExist = new Array[Boolean](PTL)
    val oldItemValues = new Array[MiProp](PTL)
    oldItems.foreach: oi =>
      oldItemValues(oi.propTypeId.ordinal) = oi

    // newItems/oldItems is always a list, foreach is faster
    foreach(newItems): ni =>
      val ord = ni.propTypeId.ordinal
      newItemsExist(ord) = true
      oldItemValues(ord) match
        case null =>
          addedBuilder += ni
        case oi   =>
          if !ni.renderOnceOnly || !ni.equals(oi) then existingBuilder += ni

    foreach(oldItems): oi =>
      if !newItemsExist(oi.propTypeId.ordinal) then removedBuilder = oi :: removedBuilder

    PropDiff(addedBuilder.result(), removedBuilder, existingBuilder.result())

  private inline def diffProps1(
      oldItem: MiProp,
      newItem: MiProp
  ): PropDiff =
    if oldItem.propTypeId == newItem.propTypeId then
      if !newItem.renderOnceOnly || !newItem.equals(oldItem) then PropDiff(Nil, Nil, newItem :: Nil)
      else EmptyPropDiff
    else PropDiff(newItem :: Nil, oldItem :: Nil, Nil)

  inline def diffProps(oldItems: List[MiProp], newItems: List[MiProp]): PropDiff =
    if oldItems.isEmpty && newItems.isEmpty then Diff.EmptyPropDiff
    else if oldItems.sizeCompare(1) == 0 && newItems.sizeCompare(1) == 0 then diffProps1(oldItems.head, newItems.head)
    else diffProps2Plus(oldItems, newItems)

  inline def toMapFast(l: List[RenderNode]): mutable.Map[String, RenderNode] =
    val m = new mutable.HashMap[String, RenderNode](256, mutable.HashMap.defaultLoadFactor)
    foreach(l): a =>
      m(a.mi.id) = a
    m

  inline def foreach[A](l: List[A])(f: A => Unit): Unit =
    var these = l
    while !these.isEmpty do
      f(these.head)
      these = these.tail

  private val QSS = 1024
  opaque type QuickStringSet = Array[AnyRef]
  def emptyQuickStringSet: QuickStringSet = new Array[AnyRef](QSS)
  extension (set: QuickStringSet)
    def +=(s: String): Unit          =
      val hash = abs(s.##) % QSS
      set(hash) match
        case null                       => set(hash) = s
        case other: String              => set(hash) = s :: other :: Nil
        case l: List[String] @unchecked => set(hash) = s :: l
    def contains(s: String): Boolean =
      val hash = abs(s.##) % QSS
      set(hash) match
        case null                       => false
        case other: String              => s.equals(other)
        case l: List[String] @unchecked => l.contains(s)

case class OldNew[A](oldValue: A, newValue: A)
