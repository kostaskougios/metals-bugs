package world.model.capabilities

import org.easygame.maths.MathExt.max
import world.model.Types.DefenceVsHardAttack
import world.model.Types.DefenceVsSoftAttack
import world.model.ordnance.OrdnanceDef

case class ArmourCapability(againstSoftAttack: DefenceVsSoftAttack, againstHardAttack: DefenceVsHardAttack, isEmpty: Boolean = false) extends Capability:
  override def name = "Armour"

  def damagePerHit(attackingOrdDef: OrdnanceDef): Double = max(
    if againstHardAttack > 0 then attackingOrdDef.hardAttack / againstHardAttack else 0,
    if againstSoftAttack > 0 then attackingOrdDef.softAttack / againstSoftAttack else 0
  )

  def isHardTarget: Boolean          = againstHardAttack > againstSoftAttack
  def *(f: Double): ArmourCapability = copy(againstSoftAttack = againstSoftAttack * f, againstHardAttack = againstHardAttack * f)
  override def asTable               = List(
    CapabilityRowValue(CapabilityIcons.DefenceVsSoftAttack, "Defence vs Soft Attack", againstSoftAttack, "How much defence this has against a soft attack"),
    CapabilityRowValue(CapabilityIcons.DefenceVsHardAttack, "Defence vs Hard Attack", againstHardAttack, "How much defence this has against hard attack")
  )

object ArmourCapability:
  val None                                                      = ArmourCapability(0, 0, true)
  def summarize(caps: List[ArmourCapability]): ArmourCapability = ArmourCapability(caps.map(_.againstSoftAttack).sum, caps.map(_.againstHardAttack).sum)

  val TracksArmourCapability     = ArmourCapability(100, 10)
  val TracksArmourCapabilityPlus = ArmourCapability(120, 15)
  val WheelsArmourCapability     = ArmourCapability(2, 1)

  val MinGunArmour         = ArmourCapability(500, 20)
  val MinCraneArmour       = ArmourCapability(50, 5)
  val MinTurretArmour      = ArmourCapability(500, 50)
  val MinMachinegunArmour  = ArmourCapability(10, 1)
  val MinBuildingArmour    = ArmourCapability(250, 50)
  val MinArmourPlateArmour = ArmourCapability(100, 50)
  val MinFuelArmour        = ArmourCapability(2, 1)

  val MinBuildingBaseArmour = ArmourCapability(500, 500)
