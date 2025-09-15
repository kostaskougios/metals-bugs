package game.model

trait IdProvider[ID, A]:
  def apply(a: A): ID

extension [ID, A, CC[X] <: Seq[X]](s: CC[A])(using idP: IdProvider[ID, A])
  def containsSameId(id2: A): Boolean = s.exists(i => idP(i) == idP(id2))

  def `!=id=`(s2: IterableOnce[A]): Boolean = ! `=id=`(s2)
  def `=id=`(s2: IterableOnce[A]): Boolean  = s.map(idP.apply).toList == s2.iterator.map(idP.apply).toList
  def getById(id: ID): A                    = findById(id).get
  def getByIdTyped[B <: A](id: ID): B       = getById(id).asInstanceOf[B]
  def findById(id: ID): Option[A]           = s.find(i => idP(i) == id)
  def toMapById: Map[ID, A]                 = s.map(v => (idP(v), v)).toMap
  def toIdSet: Set[ID]                      = s.map(idP.apply).toSet

  def duplicates: Set[ID]                     = s.groupBy(idP.apply).filter(_._2.size > 1).keySet
  def hasDuplicates: Boolean                  = s.duplicates.nonEmpty
  def distinctById: List[A]                   = s.distinctBy(idP.apply).toList
  def throwExceptionIfDuplicatesExist(): Unit = if s.hasDuplicates then throw IllegalStateException(s"Duplicates : ${s.duplicates}")

extension [ID, A](s: Seq[A])
  /** @return
    *   (added, removed, updated)
    */
  def diffDifferentType[B](s2: Seq[B])(using idPA: IdProvider[ID, A], idPB: IdProvider[ID, B]): (Seq[B], Seq[A], Seq[(A, B)]) =
    val ids    = s.map(idPA.apply).toSet
    val ids2   = s2.map(idPB.apply).toSet
    val s2ById = s2.map(i2 => (idPB(i2), i2)).toMap

    val added   = s2.filterNot(i2 => ids(idPB(i2)))
    val removed = s.filterNot(i => ids2(idPA(i)))
    val updated = s.flatMap: i =>
      s2ById
        .get(idPA(i))
        .map: i2 =>
          (i, i2)
    (added, removed, updated)
