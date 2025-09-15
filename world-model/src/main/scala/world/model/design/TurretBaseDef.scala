package world.model.design

import org.easygame.model.Vector3d
import world.model.BuildCost
import world.model.capabilities.ArmourCapability
import world.model.capabilities.CarryCapability

final case class TurretBaseDef(
    id: Int,
    name: String,
    modelName: String,
    override val armourCapability: ArmourCapability,
    override val carryCapability: CarryCapability,
    cost: BuildCost,
    techLevel: Int,
    scale: Vector3d = Vector3d.One,
    canBePainted: Boolean = true,
    override val mapDPosition: Vector3d = Vector3d.Zero
) extends PartDef:
  override def slotType           = SlotType.TurretBase
  override def designerPanelScale = 1
  override def isWeapon: Boolean  = false
  override def isTrack: Boolean   = false
  override def isStaticBuilding   = true
  override def isBody             = true

object TurretBaseDef:
  val StdTurretBaseDPos = Vector3d(0, 0.4, 0)

  val TurretBaseMkI   = TurretBaseDef(
    10000,
    "MK I Turret Base",
    "mk1-turret-base",
    ArmourCapability(800, 90),
    CarryCapability.ChassisCarry * 0.5,
    BuildCost(iron = 20, work = 20, money = 30),
    2,
    mapDPosition = StdTurretBaseDPos
  )
  val TurretBaseType1 = TurretBaseDef(
    10001,
    "Type 1 Turret Base",
    "type1-turret-base",
    ArmourCapability(800, 90),
    CarryCapability.ChassisCarry * 0.5,
    BuildCost(iron = 15, work = 15, money = 40),
    1,
    mapDPosition = StdTurretBaseDPos
  )

  val All = Seq(
    TurretBaseMkI,
    TurretBaseType1
  )
