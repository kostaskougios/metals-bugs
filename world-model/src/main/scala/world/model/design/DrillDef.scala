package world.model.design

import org.easygame.model.Vector3d
import world.model.BuildCost
import world.model.capabilities.ArmourCapability
import world.model.capabilities.GatherCapability

case class DrillDef(
    id: Int,
    name: String,
    modelName: String,
    override val armourCapability: ArmourCapability,
    override val gatherCapability: GatherCapability,
    cost: BuildCost,
    techLevel: Int,
    scale: Vector3d = Vector3d.One,
    canBePainted: Boolean = true,
    override val designerScale: Double = 1
) extends PartDef:
  override def slotType           = SlotType.Drill
  override def isWeapon: Boolean  = false
  override def isTrack: Boolean   = false
  override def isStaticBuilding   = false
  override def isBody             = false
  override def designerPanelScale = 1

object DrillDef:
  val DrillMkI = DrillDef(
    60000,
    "Drill Mk I",
    "mk1-drill",
    ArmourCapability.MinCraneArmour,
    GatherCapability.MinDrill,
    BuildCost(0, 0, 50, 10, 60, money = 80),
    1
  )

  val All = List(DrillMkI)
