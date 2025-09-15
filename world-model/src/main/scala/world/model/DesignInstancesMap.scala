package world.model

import scala.collection.immutable.IntMap

import game.model.*

class DesignInstancesMap(val dis: Map[Coords, List[DesignInstance]], val byId: IntMap[DesignInstance]):
  override def equals(that: Any): Boolean = that match
    case dim: DesignInstancesMap => dim.dis == dis && dim.byId == byId
    case _                       => false

  override def hashCode(): Int  = dis.hashCode()
  override def toString: String = s"DesignInstancesMap(${dis.size},${byId.size})"

  def size: Int                                 = dis.size
  def +(di: DesignInstance): DesignInstancesMap =
    val uDis = dis.updatedWith(di.coords):
      case Some(l) => Some(l |+ di)
      case None    => Some(List(di))
    new DesignInstancesMap(uDis, byId + (di.id -> di))

  def -(di: DesignInstance): DesignInstancesMap =
    val l = apply(di.coords)
    if !l.exists(_ `=id=` di) then
      throw IllegalArgumentException(
        s"di not at it's coords: expected ${di.toSummaryString} at ${di.coords} but found ${l.map(_.toSummaryString)} "
      )
    new DesignInstancesMap(dis + (di.coords -> (l |- di)), byId - di.id)

  def ++(dis: Iterable[DesignInstance]): DesignInstancesMap =
    dis.foldLeft(this): (diMap, di) =>
      diMap + di

  def --(dis: Iterable[DesignInstance]): DesignInstancesMap =
    dis.foldLeft(this): (diMap, di) =>
      diMap - di

  def -(c: Coords): DesignInstancesMap =
    val ids = apply(c).map(_.id)
    new DesignInstancesMap(dis - c, byId -- ids)

  lazy val maxDesignInstanceId: Int = designInstancesIterable.map(_.id).maxOption.getOrElse(0)

  def designInstancesIterable: Iterable[DesignInstance]               = byId.values
  def designInstancesIn(coordsXZ: Set[CoordsXZ]): Seq[DesignInstance] =
    designInstancesIterable
      .filter: di =>
        coordsXZ(di.coords.toXZ)
      .toSeq

  def contains(coords: Coords): Boolean                              = apply(coords).nonEmpty
  def isPassable(coords: Coords): Boolean                            = !contains(coords)
  def get(id: Int): Option[DesignInstance]                           = byId.get(id)
  def get(di: Id[Int, DesignInstance]): Option[DesignInstance]       = byId.get(di.id)
  def getOrElse(id: Int, default: => DesignInstance): DesignInstance = byId.getOrElse(id, default)
  def apply(coords: Coords): List[DesignInstance]                    = dis.getOrElse(coords, Nil)
  def apply(id: Int): DesignInstance                                 = byId(id)
  def apply(ref: Id[Int, DesignInstance]): DesignInstance            = apply(ref.id)

  def getForIterable(player: Id[String, Player]): Iterable[DesignInstance] = designInstancesIterable.filter(_.player `=id=` player)
  def getFor(player: Id[String, Player]): List[DesignInstance]             = getForIterable(player).toList
  def getSortedById(player: Player): Seq[DesignInstance]                   = getFor(player).sortBy(_.id)

  def |++(newOrUpdatedDis: Seq[DesignInstance]): DesignInstancesMap =
    newOrUpdatedDis.foldLeft(this): (diMap, di) =>
      diMap |+ di
  def |+(updatedDi: DesignInstance): DesignInstancesMap             =
    get(updatedDi.id)
      .map: oldDi =>
        update(oldDi, updatedDi)
      .getOrElse(this + updatedDi)

  private def update(oldDi: DesignInstance, newDi: DesignInstance): DesignInstancesMap =
    this - oldDi + newDi

  def map(f: DesignInstance => DesignInstance): DesignInstancesMap =
    val mappedValues = designInstancesIterable.map(f).toSeq
    new DesignInstancesMap(
      mappedValues.groupBy(_.coords).view.mapValues(_.toList).toMap,
      IntMap.from(mappedValues.map(di => (di.id, di)))
    )

  def designInstancesCreatedAfterThis(updatedDIM: DesignInstancesMap): Iterable[DesignInstance] =
    updatedDIM.designInstancesIterable.filter(_.id > maxDesignInstanceId)

  def updateLoadConfigForAllDIsUsingIt(player: Player, lc: LoadConfig): List[DesignInstance] =
    val lcRef = lc.toRef
    getFor(player)
      .map(di => (di, di.pisThatUse(lcRef)))
      .filter(_._2.nonEmpty)
      .map: (di, pis) =>
        di |++ pis.map(_.changeLoadConfig(lc))

  def updateManufacturingConfigForAllDIsUsingIt(player: Player, lc: ManufactureConfig): List[DesignInstance] =
    val lcRef = lc.toRef
    getFor(player)
      .map(di => (di, di.pisThatUse(lcRef)))
      .filter(_._2.nonEmpty)
      .map: (di, pis) =>
        di |++ pis.map(_.changeManufactureConfig(lc))

  def toSummaryString: String =
    designInstancesIterable
      .map: di =>
        s"${di.coords} -> ${di.toSummaryString}"
      .mkString("\n")

object DesignInstancesMap:
  val Empty                                             = new DesignInstancesMap(Map.empty, IntMap.empty)
  def apply(s: Seq[DesignInstance]): DesignInstancesMap =
    val m    = s.groupBy(_.coords).view.mapValues(_.toList).toMap
    val byId = IntMap.from(s.map(di => (di.id, di)))
    if byId.size != s.size then throw IllegalArgumentException(s"duplicate DI ids.")
    new DesignInstancesMap(m, byId)
