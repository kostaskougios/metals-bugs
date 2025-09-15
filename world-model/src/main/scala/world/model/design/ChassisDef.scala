package world.model.design

import org.easygame.model.Vector3d
import world.model.BuildCost
import world.model.capabilities.*

case class ChassisDef(
    id: Int,
    name: String,
    modelName: String,
    override val armourCapability: ArmourCapability,
    override val fuelLoadCapability: FuelLoadCapability,
    override val carryCapability: CarryCapability,
    cost: BuildCost,
    techLevel: Int,
    scale: Vector3d = Vector3d.One,
    override val mapDPosition: Vector3d = StdRootPartDMapPosition,
    canBePainted: Boolean = true,
    override val moveRule: MoveRule = AllMoveCapsMustBeAvailableRule
) extends PartDef:
  override def slotType           = SlotType.Chassis
  override def designerPanelScale = 1
  override def isWeapon: Boolean  = false
  override def isTrack: Boolean   = false
  override def isStaticBuilding   = false
  override def isBody             = true

object ChassisDef:
  val StdRootPartDMapPosition = Vector3d(0, 0.8, 0)
  val MkI                     = ChassisDef(
    2000,
    "MK I Chassis",
    "mk1-chassis",
    ArmourCapability(1000, 100),
    FuelLoadCapability.Barrel * 2,
    CarryCapability.ChassisCarry,
    BuildCost(iron = 40, work = 10, money = 40),
    1
  )
  val MkIPlus                 = ChassisDef(
    2001,
    "MK I+ Chassis",
    "mk1-chassis",
    ArmourCapability(1200, 150),
    FuelLoadCapability.Barrel * 2,
    CarryCapability.ChassisCarry,
    BuildCost(iron = 55, work = 15, money = 50),
    2
  )
  val MkIPlusPlus             = ChassisDef(
    2002,
    "MK I++ Chassis",
    "mk1-chassis",
    ArmourCapability(1500, 200),
    FuelLoadCapability.Barrel * 2,
    CarryCapability.ChassisCarry,
    BuildCost(iron = 100, work = 30, money = 60),
    3
  )
  val All                     = Seq(
    MkI,
    MkIPlus,
    MkIPlusPlus
  )
