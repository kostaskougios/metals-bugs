package game.model

import scala.math.Ordering.Implicits.infixOrderingOps

trait IdTree[ID, A <: IdTree[ID, A]] extends Id[ID, A] with Children[A]:
  this: A =>
  def replaceInTree(a: A): A =
    if id == a.id then if a.eq(this) then this else a
    else
      // Optimized for performance and fewer instance creation
      var shouldReplace = false
      val ch            = children.map: c =>
        val cu = c.replaceInTree(a)
        if cu.ne(c) then shouldReplace = true
        cu
      if shouldReplace then withChildren(ch) else this

  /** p1 -> p2 -> p then this returns List(p1, p2)
    */
  def parentsOf(a: A): List[A] =
    trace(a).dropRight(1)

  def parentOf(a: A): A = parentsOf(a).last

  /** p1 -> p2 -> a then this returns List(p1, p2, a)
    */
  def trace(a: A): List[A] =
    if a `=id=` this then List(this)
    else if children.isEmpty then Nil
    else
      children.map(_.trace(a)).find(_.nonEmpty) match
        case None    => Nil
        case Some(l) => this :: l

  def maxId(using Zero[ID], Ordering[ID]): ID =
    val cm = if children.isEmpty then Zero[ID] else children.map(_.maxId).max
    if cm > id then cm else id

  def |-(a: A): Option[A] =
    if a `=id=` this then None
    else
      Some(
        withChildren(children.flatMap(_ |- a))
      )

  /** search in this and it's children
    */
  def getById(id: ID): A     = findById(id) match
    case Some(x) => x
    case None    => throw IllegalArgumentException(s"item with id=$id not found in this tree: $this")
  def ref(ref: Id[ID, A]): A = findByRef(ref) match
    case Some(x) => x
    case None    => throw IllegalArgumentException(s"item with ref=$ref not found in this tree: $this")

  def refOpt(ref: Id[ID, A]): Option[A]    = findById(ref.id)
  def findByRef(ref: Id[ID, A]): Option[A] = findById(ref.id)
  def findById(id: ID): Option[A]          =
    if this.id == id then Some(this)
    else children.flatMap(_.findById(id)).headOption

  /** only searches in children of this
    */
  def findChildWithId(id: ID): Option[A] = children.find(_.id == id)
  def childWithRef(ref: Id[ID, A]): A    = findChildWithId(ref.id).get
  def childWithId(id: ID): A             = findChildWithId(id).get
