package world.model

import java.util

import scala.collection.immutable.IntMap

import world.model.Map3D.createACopy
import world.model.Map3D.createZCopy

type M3DI = IntMap[Hex]
type M3D  = Array[Array[M3DI]]

class Map3D(
    val maxX: Int,
    val maxZ: Int,
    private val m: M3D,
    val resourcesPerXZ: Map[CoordsXZ, List[Resource]]
):
  lazy val allResources: List[Resource]                        = resourcesPerXZ.values.flatten.toList
  lazy val coordsByResourceDef: Map[ResourceDef, List[Coords]] = allResources.groupMap(_.resourceDef): r =>
    val h = topMostHexAt(r.coordsXZ)
    h.coords

  def resourcesAt(cxz: CoordsXZ): List[Resource] = resourcesPerXZ.getOrElse(cxz, Nil)
  def withResources(res: List[Resource]): Map3D  = new Map3D(maxX, maxZ, m, res.groupBy(_.coordsXZ))

  def values: Iterable[Hex] =
    for
      xa <- m
      za <- xa
      h  <- za.values
    yield h

  def allCoordsFor(coordsXZ: Iterable[CoordsXZ]): List[Coords] = coordsXZ.flatMap(xz => apply(xz).values.map(_.coords)).toList

  def fill(x1: Int, z1: Int, x2: Int, z2: Int, height: Int, hexDef: HexDef): Map3D =
    val m3d = createACopy(m, maxX, maxZ)
    for
      x <- x1 to x2
      z <- z1 to z2
    do m3d(x)(z) = m3d(x)(z) + (height -> Hex(Coords(x, height, z), hexDef))
    new Map3D(maxX, maxZ, m3d, resourcesPerXZ)

  def ++(rs: List[Resource]): Map3D =
    val resources = rs.foldLeft(resourcesPerXZ): (rm, r) =>
      rm.updatedWith(r.coordsXZ):
        case None    => Some(List(r))
        case Some(l) => Some(r :: l)
    new Map3D(maxX, maxZ, m, resources)

  def ++(cs: Seq[Hex]): Map3D =
    cs.foldLeft(this): (m, h) =>
      m + h

  def +(hex: Hex): Map3D =
    val m3d = createZCopy(m, hex.coords.x)
    m3d(hex.coords.x)(hex.coords.z) = m3d(hex.coords.x)(hex.coords.z) + (hex.coords.y -> hex)
    new Map3D(maxX, maxZ, m3d, resourcesPerXZ)

  def --(coords: Seq[Coords]): Map3D =
    coords.foldLeft(this): (m, c) =>
      m - c
  def -(coords: Coords): Map3D       =
    val m3d = createACopy(m, maxX, maxZ)
    m3d(coords.x)(coords.z) = m3d(coords.x)(coords.z) - coords.y
    new Map3D(maxX, maxZ, m3d, resourcesPerXZ)

  def apply(coords: CoordsXZ): IntMap[Hex] =
    val x = coords.x
    val z = coords.z
    if isWithinMap(x, z) then m(x)(z)
    else IntMap.empty

  def hexesAtIterable(coords: CoordsXZ): Iterable[Hex] = apply(coords).values

  def apply(coords: Coords): Hex =
    val x = coords.x
    val z = coords.z
    if isWithinMap(x, z) then
      val zm = m(x)(z)
      val h  = zm.get(coords.y)
      h.getOrElse(Hex.Undefined)
    else Hex.Undefined

  def apply(x: Int, y: Int, z: Int): Hex = apply(Coords(x, y, z))
  def apply(x: Int, z: Int): IntMap[Hex] = apply(CoordsXZ(x, z))

  def heightsAt(coords: CoordsXZ): Iterable[Int] = m(coords.x)(coords.z).keys

  /** The top most z coordinate on the specific coords
    */
  def maxHeightAt(coords: CoordsXZ): Int  =
    val hs = heightsAt(coords)
    if hs.isEmpty then throw IllegalStateException(s"no maxHeightAt($coords)")
    hs.max
  def topMostHexAt(coords: CoordsXZ): Hex = apply(coords)(maxHeightAt(coords))

  def hasYAt(coords: CoordsXZ): Boolean = m(coords.x)(coords.z).nonEmpty

  def minHeight: Int = values.map(_.coords.y).min

  def makeSureNoHoles(): Unit =
    for
      x <- 0 until maxX
      z <- 0 until maxZ
    do
      val m = apply(x, z)
      if m.isEmpty || m.values.forall(_.isUndefined) then throw new IllegalStateException(s"hole found at $x,$z. m=$m")

  override def hashCode(): Int           = toSeq.hashCode()
  override def equals(obj: Any): Boolean =
    obj match
      case map: Map3D => map.maxX == maxX && map.maxZ == maxZ && toSeq.sortBy(_.coords.toTuple) == map.toSeq.sortBy(_.coords.toTuple)
      case _          => false

  override def toString = s"Map3D(num of hexes = ${toSeq.size})"
  def toSeq: Seq[Hex]   = values.toSeq

  def toAsciiXYMapString: String =
    val map = (0 to maxZ).map: z =>
      val line = (0 to maxX).map: x =>
        val coords = CoordsXZ(x, z)
        if hasYAt(coords) then
          val y = maxHeightAt(coords)
          val h = apply(x, y, z)
          h.getClass.getSimpleName.charAt(0)
        else '-'
      line.mkString
    map.mkString("\n")

  /** to be used by navigation only to decide if it can consider c as navigable.
    */
  def isHexAtCoordsNavigableAndNotBlockedByAHexAboveIt(c: Coords): Boolean =
    if isWithinMap(c.toXZ) then
      val h = apply(c)
      !h.isUndefined && !h.isWater && !h.impassable && apply(c.upY).isUndefined
    else false

  def isWithinMap(cxz: CoordsXZ): Boolean  = isWithinMap(cxz.x, cxz.z)
  def isWithinMap(x: Int, z: Int): Boolean = x >= 0 && z >= 0 && x <= maxX && z <= maxZ

  def includeWorldEdge(x: Int, z: Int): IntMap[Hex] =
    val m = apply(x, z)
    if x == -1 || x == maxX + 1 || z == -1 || z == maxZ + 1 then
      val xm  = if x == -1 then apply(0, z).keys.map(y => y -> Hex.WorldEdge.withCoords(Coords(x, y, z))).toMap else Map.empty
      val xmx = if x == maxX + 1 then apply(maxX, z).keys.map(y => y -> Hex.WorldEdge.withCoords(Coords(x, y, z))).toMap else Map.empty
      val zm  = if z == -1 then apply(x, 0).keys.map(y => y -> Hex.WorldEdge.withCoords(Coords(x, y, z))).toMap else Map.empty
      val zmx = if z == maxZ + 1 then apply(x, maxZ).keys.map(y => y -> Hex.WorldEdge.withCoords(Coords(x, y, z))).toMap else Map.empty
      m ++ xm ++ zm ++ xmx ++ zmx
    else m

  def findContinuousHexesInY(x: Int, z: Int): Seq[ContinuousHex] =
    val mxz = includeWorldEdge(x, z)
    val ys  = mxz.keys.toList.sorted.reverse
    if ys.isEmpty then Nil
    else
      ys.tail.foldLeft(List(ContinuousHex(ys.head, 1, mxz(ys.head)))): (hs, y) =>
        val c = hs.head
        if y == c.topY - c.span && mxz(y).isSameTypeAs(c.hex) then c.increaseSpan :: hs.tail
        else ContinuousHex(y, 1, mxz(y)) :: hs

  def topMostCoordsOf(x: Int, z: Int): Coords = Coords(x, maxHeightAt(CoordsXZ(x, z)), z)

object Map3D:
  def empty(maxX: Int, maxZ: Int): Map3D = new Map3D(maxX, maxZ, createM3D(maxX, maxZ), Map.empty)
  def apply(maxX: Int, maxZ: Int, s: Seq[Hex], resourcesPerXZ: Map[CoordsXZ, List[Resource]] = Map.empty): Map3D =
    val m3d = createM3D(maxX, maxZ)
    for h <- s do m3d(h.coords.x)(h.coords.z) = m3d(h.coords.x)(h.coords.z) + (h.coords.y -> h)
    new Map3D(maxX, maxZ, m3d, resourcesPerXZ)

  private def createM3D(maxX: Int, maxZ: Int): M3D =
    val m3d = new M3D(maxX + 1)
    for i <- 0 to maxX do
      val a = new Array[M3DI](maxZ + 1)
      for j <- 0 to maxZ do a(j) = IntMap.empty[Hex]
      m3d(i) = a
    m3d

  private def createACopy(src: M3D, maxX: Int, maxZ: Int): M3D =
    val copy = createM3D(maxX, maxZ)
    copyM3d(src, copy, maxX, maxZ)
    copy

  private def createZCopy(src: M3D, atX: Int): M3D =
    val orig  = src(atX)
    val copyZ = util.Arrays.copyOf(orig, orig.length)
    val copyX = util.Arrays.copyOf(src, src.length)
    copyX(atX) = copyZ
    copyX

  private def copyM3d(src: M3D, dest: M3D, maxX: Int, maxZ: Int): Unit =
    for
      x <- 0 to maxX
      z <- 0 to maxZ
    do dest(x)(z) = src(x)(z)

case class ContinuousHex(topY: Int, span: Int, hex: Hex):
  def increaseSpan = copy(span = span + 1)
