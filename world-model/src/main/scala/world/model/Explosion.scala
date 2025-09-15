package world.model

import org.easygame.model.Vector3d

final case class Explosion(
    id: Int,
    impactTime: ReplayTime,
    explosionDef: ExplosionDef,
    position: Vector3d
):
  def coords: Coords = position.toCoords

  def toSummaryString = s"Explosion($id,${explosionDef.modelName},$position)"
