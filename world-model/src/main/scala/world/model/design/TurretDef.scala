package world.model.design

import org.easygame.model.Vector3d
import world.model.BuildCost
import world.model.capabilities.*

case class TurretDef(
    id: Int,
    name: String,
    modelName: String,
    override val armourCapability: ArmourCapability,
    override val carryCapability: CarryCapability,
    cost: BuildCost,
    techLevel: Int,
    scale: Vector3d = Vector3d.One,
    canBePainted: Boolean = true
) extends PartDef:
  override def slotType           = SlotType.Turret
  override def designerPanelScale = 2
  override def isWeapon: Boolean  = false
  override def isTrack: Boolean   = false
  override def isStaticBuilding   = false
  override def isBody             = false

object TurretDef:
  val MkI       =
    TurretDef(
      4000,
      "MK I Turret",
      "mk1-turret",
      ArmourCapability.MinTurretArmour * 1.5,
      CarryCapability.TurretCarryHigh,
      BuildCost(iron = 20, work = 20, money = 60),
      2
    )
  val MkIPlus   =
    TurretDef(
      4001,
      "MK I+ Turret",
      "mk1-turret",
      ArmourCapability.MinTurretArmour * 1.8,
      CarryCapability.TurretCarryHigh * 1.2,
      BuildCost(iron = 26, work = 27, money = 80),
      3
    )
  val TypeI     = TurretDef(
    4002,
    "Type I Turret",
    "type1-turret",
    ArmourCapability.MinTurretArmour,
    CarryCapability.TurretCarryLow,
    BuildCost(iron = 14, work = 12, money = 40),
    1
  )
  val TypeIPlus =
    TurretDef(
      4003,
      "Type I+ Turret",
      "type1-turret",
      ArmourCapability.MinTurretArmour * 1.2,
      CarryCapability.TurretCarryLow * 1.2,
      BuildCost(iron = 18, work = 18, money = 50),
      1
    )
  val X1        =
    TurretDef(
      4004,
      "X1 Turret",
      "x1-turret",
      ArmourCapability.MinTurretArmour * 2,
      CarryCapability.TurretCarryHigh,
      BuildCost(iron = 30, work = 40, money = 100),
      4
    )

  val All = Seq(
    MkI,
    MkIPlus,
    TypeI,
    TypeIPlus,
    X1
  )
