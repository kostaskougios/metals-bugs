package world.model.design

import org.easygame.model.Vector3d
import world.model.BuildCost
import world.model.capabilities.*
import world.model.ordnance.OrdnanceDef.*

case class MachinegunDef(
    id: Int,
    name: String,
    modelName: String,
    override val attackCapability: AttackCapability,
    override val armourCapability: ArmourCapability,
    cost: BuildCost,
    techLevel: Int,
    scale: Vector3d = Vector3d.One,
    canBePainted: Boolean = true
) extends PartDef:
  override def slotType           = SlotType.Machinegun
  override def designerPanelScale = 4
  override def isWeapon: Boolean  = true
  override def isTrack: Boolean   = false
  override def isStaticBuilding   = false
  override def isBody             = false

object MachinegunDef:
  private val Attack12_7mmMachineGun = AttackCapability(List(Round12_7mmAP, Round12_7mmHE), 50, 0, AccuracyPerDistance.Acc12_7mm, 0.5)
  private val Attack7_62mmMachineGun = AttackCapability(List(Round7_62mmAP, Round7_62mmHE), 50, 0, AccuracyPerDistance.Acc7_62mm, 0.5)

  val MkI12_7mm = MachinegunDef(
    5000,
    "MK I 12.7mm machinegun",
    "mk1-12_7mm-machinegun",
    Attack12_7mmMachineGun,
    ArmourCapability.MinMachinegunArmour,
    BuildCost(iron = 5, work = 10, money = 10),
    3
  )
  val MkI50cal  = MachinegunDef(
    5001,
    "MK I 7.62mm machinegun",
    "mk1-_50cal-machinegun",
    Attack7_62mmMachineGun,
    ArmourCapability.MinMachinegunArmour,
    BuildCost(iron = 4, work = 7, money = 5),
    1
  )

  val All = Seq(
    MkI12_7mm,
    MkI50cal
  )
