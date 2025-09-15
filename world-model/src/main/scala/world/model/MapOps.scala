package world.model

class MapOps(map: Map3D, diMap: DesignInstancesMap):
  /** Returns true if coords are passable for a design instance. Makes sure the hex is passable but also there is no other DI in the way.
    */
  def isPassable(coords: Coords, di: DesignInstance): Boolean =
    val hex = map(coords)
    !hex.isUndefined && !hex.isWater && diMap.apply(coords).filter(_.id != di.id).isEmpty
