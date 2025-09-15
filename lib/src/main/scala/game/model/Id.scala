package game.model

import scala.collection.Factory
import scala.collection.IterableFactoryDefaults

trait Id[ID, A <: Id[ID, A]]:
  def id: ID
  def `=id=`(id2: Id[ID, A]): Boolean   = id == id2.id
  def `!=id`(id2: Id[ID, A]): Boolean   = id != id2.id
  def isSame(other: Id[ID, A]): Boolean = this `=id=` other

object Id:
  given [ID, A <: Id[ID, A]]: IdProvider[ID, A] with
    def apply(a: A) = a.id

extension [ID, A <: Id[ID, A], CC[X] <: IterableOnce[X] & IterableFactoryDefaults[X, CC]](s: CC[A])
  def findByRef[B <: Id[ID, A]](ref: B): Option[A] = s.iterator.find(i => i.id == ref.id)
  def getByRef[B <: Id[ID, A]](ref: B): A          = findByRef(ref).get

  /** replaces a in the Seq[A] if it exists, NOOP if it doesn't exist
    */
  def update(a: A): CC[A]                                      = s.map: b =>
    if a.id == b.id then a else b
  def |+(a: A)(using f: Factory[A, CC[A]]): CC[A]              = if s.exists(_.id == a.id) then s.update(a) else (Iterator(a) ++ s).to(f)
  def |++(all: Iterable[A])(using f: Factory[A, CC[A]]): CC[A] =
    all.foldLeft(s): (s1, a) =>
      s1 |+ a

  def removeById(id: ID): CC[A] = s.filterNot(_.id == id)

  def |-(a: Id[ID, A]): CC[A]                                                      = s.filterNot(_.id == a.id)
  def |--(all: Iterable[A]): CC[A]                                                 =
    all.foldLeft(s): (s1, a) =>
      s1 |- a
  def addOrModify(id: ID, zeroValue: A)(f: A => A)(using Factory[A, CC[A]]): CC[A] =
    val newA = s.find(_.id == id).map(f).getOrElse(f(zeroValue))
    s |+ newA
