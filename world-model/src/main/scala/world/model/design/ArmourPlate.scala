package world.model.design

import org.easygame.model.Vector3d
import world.model.BuildCost
import world.model.capabilities.ArmourCapability

final case class ArmourPlate(
    id: Int,
    name: String,
    modelName: String,
    override val armourCapability: ArmourCapability,
    cost: BuildCost,
    techLevel: Int,
    slotType: SlotType,
    scale: Vector3d = Vector3d.One,
    canBePainted: Boolean = true
) extends PartDef:
  override def designerPanelScale = 1
  override def isWeapon: Boolean  = false
  override def isTrack: Boolean   = false
  override def isStaticBuilding   = false
  override def isBody             = false

object ArmourPlate:
  val Mk1TrackArmourPlate     =
    ArmourPlate(
      22000,
      "Armour Plate MkI",
      "mk1-track-armour-plate",
      ArmourCapability.MinArmourPlateArmour,
      BuildCost(0, 0, 10, 1, 10, 5),
      1,
      SlotType.TrackArmourPlate
    )
  val Mk1PlusTrackArmourPlate =
    ArmourPlate(
      22001,
      "Armour Plate MkI+",
      "mk1-track-armour-plate",
      ArmourCapability.MinArmourPlateArmour * 1.2,
      BuildCost(0, 0, 12, 1.2, 12, 8),
      2,
      SlotType.TrackArmourPlate
    )
  val All                     = Seq(Mk1TrackArmourPlate, Mk1PlusTrackArmourPlate)
