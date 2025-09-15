package world.model

import game.collections.Array2DCache
import game.model.Id
import game.utils.Timings
import org.easygame.model.HitBoxes
import org.easygame.model.Vector3d

/** The cache is calculated on a separate fiber and may have out of date values.
  */
case class ReplayCache private (
    disPerCoordsXZ: CoordsXZ => List[DesignInstanceRef],
    fullyBuildRefs: List[DesignInstanceRef],
    diHitBoxes: HitBoxes[DiPi]
):
  def fullyBuild(tg: TroopsGame): List[DesignInstance] = fullyBuildRefs.flatMap(tg.refOpt)

  def designInstancesIn(tg: TroopsGame, coordsXZ: IterableOnce[CoordsXZ]): Iterator[DesignInstance] =
    coordsXZ.iterator.flatMap: xz =>
      disPerCoordsXZ(xz).flatMap(tg.refOpt)

  def hitsFirst(tg: TroopsGame, from: Vector3d, to: Vector3d)(acceptCondition: Id[?, ?] => Boolean): Option[Id[?, ?]] =
    HitBoxes.raycastFirstCollision(from, to): at =>
      val hexHits = tg.hexHitBoxesIfInside(at).map(_.model).filter(acceptCondition)
      if hexHits.isEmpty then diHitBoxes.firstHit(at, _ => true).map(_.model).filter(acceptCondition)
      else hexHits.headOption

object ReplayCache:
  def apply(tg: TroopsGame): ReplayCache = Timings.trackTimingStats("ReplayCache"):
    val a          = Array2DCache.manuallyPopulate[List[DesignInstanceRef]](Nil)
    var fullyBuild = List.empty[DesignInstanceRef]
    for di <- tg.diMap.designInstancesIterable do
      val l     = a(di.coords.x, di.coords.z)
      val diRef = di.toRef
      if di.isFullyBuild then fullyBuild = diRef :: fullyBuild
      a.add(di.coords.x, di.coords.z, diRef :: l)
    ReplayCache(
      cxz => a(cxz.x, cxz.z),
      fullyBuild,
      HitBoxes(tg.designInstancesHitBoxes)
    )
