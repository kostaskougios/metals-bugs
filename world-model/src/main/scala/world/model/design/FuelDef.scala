package world.model.design

import org.easygame.model.Vector3d
import world.model.BuildCost
import world.model.capabilities.*

case class FuelDef(
    id: Int,
    name: String,
    modelName: String,
    override val armourCapability: ArmourCapability,
    override val fuelLoadCapability: FuelLoadCapability,
    cost: BuildCost,
    techLevel: Int,
    override val scale: Vector3d = Vector3d.One,
    designerPanelScale: Double = 4,
    canBePainted: Boolean = true
) extends PartDef:
  override def slotType          = SlotType.Fuel
  override def isWeapon: Boolean = false
  override def isTrack: Boolean  = false
  override def isStaticBuilding  = false
  override def isBody            = false

object FuelDef:
  val All = Seq(
    FuelDef(
      3000,
      "MK I Fuel",
      "mk1-fuel",
      ArmourCapability.MinFuelArmour,
      FuelLoadCapability.Barrel,
      BuildCost(iron = 2, work = 1, money = 3),
      1
    ),
    FuelDef(
      3001,
      "MK I Fuel ++",
      "mk1-fuel",
      ArmourCapability.MinFuelArmour,
      FuelLoadCapability.Barrel * 1.5,
      BuildCost(iron = 3, work = 2, money = 5),
      3,
      scale = Vector3d.One * 1.5,
      designerPanelScale = 6
    )
  )
