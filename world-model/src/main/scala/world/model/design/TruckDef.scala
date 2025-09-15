package world.model.design

import org.easygame.model.Vector3d
import world.model.BuildCost
import world.model.capabilities.ArmourCapability
import world.model.capabilities.CarryCapability
import world.model.capabilities.CarryCapability.DefaultTroopLogisticsPriority
import world.model.capabilities.FuelLoadCapability

final case class TruckDef(
    id: Int,
    name: String,
    modelName: String,
    override val armourCapability: ArmourCapability,
    override val fuelLoadCapability: FuelLoadCapability,
    override val carryCapability: CarryCapability,
    cost: BuildCost,
    techLevel: Int,
    override val mapDPosition: Vector3d = TruckDef.StdRootPartDMapPosition,
    scale: Vector3d = Vector3d.One,
    canBePainted: Boolean = true
) extends PartDef:
  override def slotType           = SlotType.Truck
  override def designerPanelScale = 1
  override def isWeapon: Boolean  = false
  override def isTrack: Boolean   = false
  override def isStaticBuilding   = false
  override def isBody             = true

object TruckDef:
  val StdRootPartDMapPosition = Vector3d(0, 3, 0)

  val Mk1Truck = TruckDef(
    8000,
    "MkI Truck Chassis",
    "mk1-truck",
    ArmourCapability(10, 10),
    FuelLoadCapability.Barrel * 4,
    CarryCapability(50, DefaultTroopLogisticsPriority),
    BuildCost(iron = 10, work = 4, money = 60),
    1
  )

  val All = Seq(Mk1Truck)
