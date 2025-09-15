package world.model

import org.easygame.model.Vector3d

enum ExplosionDef(val modelName: String, val scale: Vector3d = Vector3d.One):
  case Standard   extends ExplosionDef("explosion1")
  case StandardX4 extends ExplosionDef("explosion1big", Vector3d.One)
