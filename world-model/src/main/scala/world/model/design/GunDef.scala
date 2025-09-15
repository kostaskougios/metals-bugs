package world.model.design

import org.easygame.model.Vector3d
import world.model.BuildCost
import world.model.capabilities.*
import world.model.ordnance.OrdnanceDef.*

case class GunDef(
    id: Int,
    name: String,
    modelName: String,
    override val armourCapability: ArmourCapability,
    override val attackCapability: AttackCapability,
    cost: BuildCost,
    techLevel: Int,
    scale: Vector3d = Vector3d.One,
    canBePainted: Boolean = false
) extends PartDef:
  override def slotType           = SlotType.Gun
  override def designerPanelScale = 1
  override def isWeapon: Boolean  = true
  override def isTrack: Boolean   = false
  override def isStaticBuilding   = false
  override def isBody             = false

object GunDef:
  val MkI45mm      = GunDef(
    6000,
    "MK I 45mm gun",
    "mk1-45mm-gun",
    ArmourCapability.MinGunArmour,
    AttackCapability(All45mm, 4, 1, AccuracyPerDistance.Acc45mm, 0.5),
    BuildCost(iron = 2, coal = 10, work = 4, money = 40),
    1
  )
  val MkIPlus45mm  = GunDef(
    6001,
    "MK I+ 45mm gun",
    "mk1-45mm-gun",
    ArmourCapability.MinGunArmour,
    AttackCapability(All45mm, 6, 1, AccuracyPerDistance.Acc45mm, 0.5),
    BuildCost(iron = 3, coal = 15, work = 7, money = 55),
    2
  )
  val MkI75mm      = GunDef(
    6002,
    "MK I 75mm gun",
    "mk1-75mm-gun",
    ArmourCapability.MinGunArmour,
    AttackCapability(All75mm, 4, 2, AccuracyPerDistance.Acc75mm, 0.5),
    BuildCost(iron = 4, coal = 14, work = 10, money = 50),
    3
  )
  val MkIPlus75mm  = GunDef(
    6003,
    "MK I+ 75mm gun",
    "mk1-75mm-gun",
    ArmourCapability.MinGunArmour,
    AttackCapability(All75mm, 6, 2, AccuracyPerDistance.Acc75mm, 0.5),
    BuildCost(iron = 6, coal = 18, work = 16, money = 60),
    4
  )
  val MkI90mm      = GunDef(
    6004,
    "MK I 90mm gun",
    "mk1-90mm-gun",
    ArmourCapability.MinGunArmour,
    AttackCapability(All90mm, 4, 2, AccuracyPerDistance.Acc90mm, 0.5),
    BuildCost(iron = 8, coal = 20, work = 18, money = 55),
    5
  )
  val MkIPlus90mm  = GunDef(
    6005,
    "MK I+ 90mm gun",
    "mk1-90mm-gun",
    ArmourCapability.MinGunArmour,
    AttackCapability(All90mm, 6, 2, AccuracyPerDistance.Acc90mm, 0.5),
    BuildCost(iron = 11, coal = 26, work = 24, money = 70),
    6
  )
  val MkI120mm     = GunDef(
    6006,
    "MK I 120mm gun",
    "mk1-120mm-gun",
    ArmourCapability.MinGunArmour,
    AttackCapability(All120mm, 4, 2, AccuracyPerDistance.Acc120mm, 0.5),
    BuildCost(iron = 12, coal = 28, work = 30, money = 65),
    7
  )
  val MkIPlus120mm = GunDef(
    6007,
    "MK I+ 120mm gun",
    "mk1-120mm-gun",
    ArmourCapability.MinGunArmour,
    AttackCapability(All120mm, 6, 2, AccuracyPerDistance.Acc120mm, 0.5),
    BuildCost(iron = 19, coal = 38, work = 45, money = 80),
    8
  )

  val All = Seq(
    MkI45mm,
    MkIPlus45mm,
    MkI75mm,
    MkIPlus75mm,
    MkI90mm,
    MkIPlus90mm,
    MkI120mm,
    MkIPlus120mm
  )
