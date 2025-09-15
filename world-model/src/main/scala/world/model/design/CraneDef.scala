package world.model.design

import org.easygame.model.Vector3d
import world.model.BuildCost
import world.model.capabilities.ArmourCapability
import world.model.capabilities.EngineeringCapability

case class CraneDef(
    id: Int,
    name: String,
    modelName: String,
    override val armourCapability: ArmourCapability,
    override val engineeringCapability: EngineeringCapability,
    cost: BuildCost,
    techLevel: Int,
    scale: Vector3d = Vector3d.One,
    canBePainted: Boolean = true,
    buildRayModel: String = "build-beam1",
    designerPanelScale: Double = 1,
    slotType: SlotType = SlotType.Crane
) extends EngineeringPartDef:
  override def isBody: Boolean   = false
  override def isWeapon: Boolean = false
  override def isTrack: Boolean  = false
  override def isStaticBuilding  = false

object CraneDef:
  val MkI           =
    CraneDef(
      7000,
      "MK I Crane",
      "mk1-crane",
      ArmourCapability.MinCraneArmour,
      EngineeringCapability.MinEngineering,
      BuildCost(iron = 10, work = 10, money = 20),
      1,
      designerPanelScale = 1.5
    )
  val MkIIndustrial =
    CraneDef(
      7001,
      "MK I Industrial Crane",
      "mk1-crane",
      ArmourCapability.MinCraneArmour * 2,
      EngineeringCapability.MinIndustrialEngineering,
      BuildCost(iron = 20, work = 20, money = 60),
      1,
      scale = Vector3d.Two,
      designerPanelScale = 2,
      slotType = SlotType.IndustrialCrane
    )
  val All           = Seq(
    MkI,
    MkIIndustrial
  )
