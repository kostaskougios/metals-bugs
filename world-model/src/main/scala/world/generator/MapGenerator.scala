package world.generator

import scala.annotation.tailrec
import scala.annotation.unused

import game.utils.AttemptFiniteTimes.attemptFiniteTimes
import game.utils.LoggerFactory.loggerFor
import org.apache.commons.math3.analysis.interpolation.SplineInterpolator
import org.easygame.maths.MathExt.TwoPi
import org.easygame.model.Vector3d
import world.model.*

class MapGenerator(
    maxX: Int,
    maxZ: Int,
    step: Int = 10,
    config: MapGeneratorConfig = MapGeneratorConfig(),
    randomYStep: (Int, Int, Int, RandomNumberGenerator) => Int = MapGenerator.randomYStep,
    mapSeed: Option[Seq[Seq[Int]]] = None,
    waterCoordsSeed: Option[Seq[Coords]] = None,
    rg: RandomNumberGenerator = RNG
):
  private val logger = loggerFor(this)

  def generateMap: Map3D =
    logger.info("Creating seed terrain")
    val seed          = createSeed(mapSeed.getOrElse(createMapSeed))
    logger.info("interpolateOn X & Z")
    val filledIn      = interpolateOnZ(interpolateOnX(seed))
    logger.info("filling gaps")
    val noGaps        = fillInGaps(filledIn)
    if noGaps.distinct.size != noGaps.size then throw new IllegalStateException("duplicate coords")
    val tm            = coordsToMap3D(noGaps)
    logger.info("creating mud")
    val withMud       = createMud(tm)
    withMud.makeSureNoHoles()
    logger.info("creating seas")
    val withSeas      = createSeas(withMud, config.waterBodies)
    logger.info("creating forests")
    val withForests   = createForests(withSeas)
    logger.info("creating snow")
    val withSnow      = createSnow(withForests)
    logger.info("creating landmarks")
    val withLandmarks = createLandmarks(withSnow)
    logger.info("creating resources")
    val withResources = createResources(withLandmarks)
    logger.info("map ready")
    withResources

  def createResources(m: Map3D): Map3D =
    val ironBodies  = createResourceBodies(m, config.ironBodies, config.ironBodyMaxRange, config.ironBodiesSpreadProbability)(xz => Iron(xz, 1000))
    val stoneBodies = createResourceBodies(m, config.stoneBodies, config.stoneBodyMaxRange, config.stoneBodiesSpreadProbability)(xz => Stone(xz, 2000))
    val coalBodies  = createResourceBodies(m, config.coalBodies, config.coalBodyMaxRange, config.coalBodiesSpreadProbability)(xz => Coal(xz, 1500))
    val woodBodies  = m.values.flatMap: h =>
      h.objectsOnTop
        .collect:
          case t: Tree =>
            Wood(
              h.coords.toXZ,
              t.variant match
                case 1 => 100
                case 2 => 150
                case 3 => 10
                case 4 => 90
                case 5 => 120
            )
    m ++ ironBodies ++ stoneBodies ++ coalBodies ++ woodBodies.toList

  private def createResourceBodies(m: Map3D, maxBodies: Int, maxRange: Int, spreadProbability: Double)(f: CoordsXZ => Resource) =
    val bodies = for
      _ <- 1 to maxBodies
      r <- attemptFiniteTimes(10):
        val x   = rg.nextInt(maxX)
        val z   = rg.nextInt(maxZ)
        val cxz = CoordsXZ(x, z)
        if m.topMostHexAt(cxz).isWater then None
        else
          Some(
            cxz
              .nearbyXZ(
                maxRange,
                m,
                nearCxz =>
                  val p = spreadProbability / cxz.distanceXZ(nearCxz)
                  rg.next() <= p
              )
              .filterNot(cxz => m.topMostHexAt(cxz).isWater)
              .toList
              .map(f)
          )
    yield r
    bodies.flatten.distinctBy(_.coordsXZ).toList

  def createLandmarks(m: Map3D): Map3D =
    val variants      = LandmarkVariant.values.toList
    val modifiedHexes = for _ <- 1 to config.landmarks yield
      val h  = m.topMostHexAt(randomCoords)
      val lv = rg.pickOne(variants)
      h.withObjectOnTop(Landmark("landmark-" + h.coords.toSummaryString, lv, Vector3d(0, rg.next(), 0)))

    val uMap         = m ++ modifiedHexes
    val updatedHexes = for
      h <- modifiedHexes
      hitboxes = h.toObjectsOnTopHitBoxes
      nxz <- h.coords.toXZ.nearbyXZ(3, uMap)
      nh  <- uMap(nxz).values if hitboxes.exists: hb =>
        val wxyz = nh.coords.toWorldXYZ
        hb.isInside(wxyz) || hb.isInside(wxyz.addY(Grid.Dy)) || hb.isInside(wxyz.addY(-Grid.Dy))
    yield nh.withImpassable(true)
    uMap ++ updatedHexes

  def createSnow(m: Map3D): Map3D =
    val modifiedHexes = for
      x <- 1 to maxX
      z <- 1 to maxZ
      coordsXZ = CoordsXZ(x, z) if m.hasYAt(coordsXZ)
      h <- m(coordsXZ).values if h.coords.y >= config.snowAboveHeight
    yield h.withSnow
    m ++ modifiedHexes

  private def randomCoords = CoordsXZ(rg.nextInt(maxX), rg.nextInt(maxZ))

  def createMud(m: Map3D): Map3D =
    val coordsXZ = for _ <- 1 to config.mudBodies yield randomCoords
    coordsXZ.foldLeft(m): (m, cxz) =>
      addMudAt(m, cxz, 0)

  private def addMudAt(m: Map3D, cxz: CoordsXZ, distance: Int): Map3D =
    val h = m.topMostHexAt(cxz)
    if h.isMud then m
    else
      val r = rg.next() - distance * config.mudBodiesChangePerDistanceModifier
      if r < 0 then m
      else
        val nm = m + h.withHexDef(HexDef.Mud)
        cxz.nearbyXZ.toList
          .filter(m.isWithinMap)
          .foldLeft(nm): (m, cxz) =>
            addMudAt(m, cxz, distance + 1)

  private val MaxTreeVariations      = 5
  def createForests(m: Map3D): Map3D =
    val modifiedHexes = for
      x <- 1 to maxX
      z <- 1 to maxZ
      coordsXZ = CoordsXZ(x, z) if m.hasYAt(coordsXZ)
    yield
      val r    = rg.nextInt(20)
      val c    = Coords(x, m.maxHeightAt(coordsXZ), z)
      val h    = m(c)
      val newH =
        if r <= 2 && h.isGrass then
          val variant = rg.nextInt(MaxTreeVariations) + 1
          h.addObjectOnTop(
            Tree(
              "tree-" + h.coords.toSummaryString,
              variant,
              rg.next() * TwoPi
            )
          )
        else h
      newH
    m ++ modifiedHexes

  def createSeasSeed(m: Map3D, waterBodies: Int): Seq[Coords] =
    val minHeight = m.minHeight
    (1 to waterBodies).map: _ =>
      @tailrec def findXYZ: Coords =
        val x = rg.nextInt(maxX)
        val z = rg.nextInt(maxZ)

        val cxz = CoordsXZ(x, z)
        val y   = m.maxHeightAt(cxz)
        if y > 0 || y < minHeight + 1 then findXYZ else cxz.andY(y + 1)
      findXYZ

  def createSeas(m: Map3D, waterBodies: Int): Map3D =
    val waterCoords = waterCoordsSeed.getOrElse(createSeasSeed(m, waterBodies))
    val minHeight   = m.minHeight
    logger.info(s"water coords seed:\n$waterCoords")
    dropSeaAt(waterCoords, m, minHeight)

  @tailrec final def dropSeaAt(cs: Seq[Coords], map: Map3D, minHeight: Int): Map3D =
    val eligibleCoords = cs.filterNot(c => !map(c).isUndefined || c.x < 0 || c.z < 0 || c.x > maxX || c.z > maxZ).distinct
    if eligibleCoords.isEmpty then map
    else
      val nm = eligibleCoords.foldLeft(map): (nm, c) =>
        if c.y < minHeight then throw IllegalStateException(s"""
               |reached depth ${c.y} but minHeight=$minHeight at $c.
               |at c = ${nm(c)}
               |at c up 1: ${nm(c.upY)}
               |""".stripMargin)
        nm + Hex.water(c)

      val ncs = eligibleCoords.flatMap(c => c.toXZ.nearbyXZ.toList.map(_.andY(c.y)) :+ c.downY)
      dropSeaAt(ncs, nm, minHeight)

  private def coordsToMap3D(coords: Seq[Coords]): Map3D =
    val maxMap = coords
      .groupBy(_.toXZ)
      .map:
        case (xz, coords) => (xz, coords.maxBy(_.y))
    Map3D(
      maxX,
      maxZ,
      coords.map: c =>
        if maxMap(c.toXZ) == c then Hex.grass(c) else Hex.mud(c)
    )

  def fillInGaps(coords: Seq[Coords]): Seq[Coords] =
    val m = coordsToMap3D(coords)
    coords.flatMap: coord =>
      val nearby = coord.toXZ.nearbyXZ
      val minY   = (m(nearby.ne).keys ++
        m(nearby.nw).keys ++
        m(nearby.w).keys ++
        m(nearby.e).keys ++
        m(nearby.sw).keys ++
        m(nearby.se).keys).minOption.getOrElse(coord.y)
      if minY <= coord.y - 1 then (minY + 1 until coord.y).map(y => coord.withY(y = y)) :+ coord
      else Seq(coord)

  def createMapSeed: Seq[Seq[Int]] =
    (0 to maxX by step).map: x =>
      (0 to maxZ by step).scanLeft(randomYStep(x, 0, config.yStep, rg)): (y, z) =>
        y + randomYStep(x, z, config.yStep, rg)

  def createSeed(mapYSeed: Seq[Seq[Int]]): Seq[Coords] =
    logger.info(s"Map seed:\n$mapYSeed")
    (0 to maxX by step)
      .zip(mapYSeed)
      .flatMap: (x, zSeed) =>
        (0 to maxZ by step)
          .zip(zSeed)
          .map: (z, y) =>
            Coords(x, y, z)

  def interpolateOnX(coords: Seq[Coords]): Seq[Coords] =
    coords
      .groupBy(_.x)
      .map: (x, coords) =>
        interpolate(coords.map(c => (c.z, c.y))).map: (z, y) =>
          Coords(x, y, z)
      .flatten
      .toSeq

  def interpolateOnZ(coords: Seq[Coords]): Seq[Coords] =
    coords
      .groupBy(_.z)
      .map: (z, coords) =>
        interpolate(coords.sortBy(_.x).map(c => (c.x, c.y))).map: (x, y) =>
          Coords(x, y, z)
      .flatten
      .toSeq

  def interpolate(s: Seq[(Int, Int)]): Array[(Int, Int)] =
    val interpolator = new SplineInterpolator
    val xs           = s.map(_._1.toDouble)
    val xa           = xs.toArray
    val ya           = s.map(_._2.toDouble).toArray
    val spline       = interpolator.interpolate(xa, ya)
    (xs.min.toInt to xs.max.toInt).toArray.map(_.toDouble).map(x => (x.toInt, spline.value(x).toInt))

object MapGenerator:
  def randomYStep(@unused x: Int, @unused z: Int, yStep: Int, rg: RandomNumberGenerator): Int = rg.nextInt(yStep + 1) - yStep / 2
