package world.model

import game.model.Id
import org.easygame.model.Model
import org.easygame.model.Vector3d
import world.model.TroopsHitBoxes.toHitBoxModels

sealed trait SurfaceObject extends Id[String, SurfaceObject]:
  def rotation: Vector3d
  def allowPrettierMap: Boolean = true
  def hitBoxModels: List[Model]

case class Tree(id: String, variant: Int, yRotation: Double) extends SurfaceObject:
  override def rotation     = Vector3d(0, yRotation, 0)
  override def hitBoxModels = Nil

case class Landmark(id: String, variant: LandmarkVariant, rotation: Vector3d = Vector3d.Zero) extends SurfaceObject:
  override def allowPrettierMap = variant.allowPrettierMap

  override def hitBoxModels = toHitBoxModels(variant.model)

enum LandmarkVariant(val modelName: String, val allowPrettierMap: Boolean = true):
  var model: Model = Model.Invalid

  case Rocks     extends LandmarkVariant("rocks-landmark")
  case Apollo    extends LandmarkVariant("apollo")
  case RockTree  extends LandmarkVariant("rock-tree-landmark")
  case Heidentor extends LandmarkVariant("heidentor")
  case Rocks2    extends LandmarkVariant("rocks-2")
  case OliveTree extends LandmarkVariant("olive-tree", allowPrettierMap = false)
