package world.model.design

import org.easygame.model.Vector3d
import world.model.BuildCost
import world.model.capabilities.ArmourCapability

final case class FortificationsDef(
    id: Int,
    name: String,
    modelName: String,
    override val armourCapability: ArmourCapability,
    cost: BuildCost,
    techLevel: Int,
    scale: Vector3d = Vector3d.One,
    canBePainted: Boolean = true,
    designerPanelScale: Double = 1
) extends PartDef:
  override def slotType              = SlotType.Fortification
  override def renderContinuousOnMap = true
  override def isWeapon: Boolean     = false
  override def isTrack: Boolean      = false
  override def isStaticBuilding      = true
  override def isBody                = true

object FortificationsDef:
  val Barricades = FortificationsDef(
    21000,
    "MK I Barricades",
    "mk1-barricade",
    ArmourCapability(150, 15),
    BuildCost(stone = 20, money = 5),
    1,
    canBePainted = false
  )
  val WoodenWall = FortificationsDef(
    21001,
    "Wooden wall",
    "wooden-wall",
    ArmourCapability(50, 5),
    BuildCost(wood = 5, money = 8),
    1,
    canBePainted = false
  )
  val All        = List(
    Barricades,
    WoodenWall
  )
