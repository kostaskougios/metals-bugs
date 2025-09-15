package world.model.capabilities

import game.utils.toPercentagex100
import world.model.Types.DistanceInHexes
import world.model.Types.RoundsPerTurn
import world.model.ordnance.OrdnanceDef

case class AttackCapability(
    ordnance: List[OrdnanceDef],
    fireRate: RoundsPerTurn,
    minDistance: DistanceInHexes,
    accuracy: List[AccuracyPerDistance], // last AccuracyPerDistance is the out-of-range one
    // accuracy modifiers modify accuracy by 0..1, where 1 is 100% chance of hitting target
    movingAccuracyModifier: Double,
    isEmpty: Boolean = false
) extends Capability:
  def canAttack: Boolean                             = ordnance.nonEmpty
  override def name                                  = "Attack"
  def accuracyAt(distance: Int): AccuracyPerDistance = accuracy.dropWhile(_.range < distance).headOption.getOrElse(accuracy.last)
  val maxDistance: Int                               = accuracy.map(_.range).maxOption.getOrElse(0)
  override def asTable                               =
    ordnance.flatMap: o =>
      Seq(
        CapabilityRowHeader(o.name),
        CapabilityRowValue(CapabilityIcons.SoftAttack, "Soft Attack", o.softAttack, "Attack strength against soft targets (i.e. soldiers)"),
        CapabilityRowValue(CapabilityIcons.HardAttack, "Hard Attack", o.hardAttack, "Attack against hard targets (i.e. tanks)"),
        CapabilityRowValue(
          CapabilityIcons.SpaceOccupied,
          "Space needed (per unit)",
          o.spaceOccupied,
          "Space needed for this ordnance. Parts of your troop design have 'carry capacity' which means they can may be able to load this"
        )
      ) ++ Seq(
        CapabilityRowValue(CapabilityIcons.FireRate, "Fire Rate", fireRate, "How many rounds per turn can this shoot."),
        CapabilityRowValue(CapabilityIcons.MinDistance, "Min Distance (Hexes)", minDistance, "The minimum distance (in hexes) that an enemy must be"),
        CapabilityRowValue(CapabilityIcons.MaxDistance, "Max Distance (Hexes)", maxDistance, "The maximum distance (in hexes) that the enemy must be"),
        CapabilityRowValue(
          CapabilityIcons.AccuracyModifier,
          "Accuracy modifier when moving",
          movingAccuracyModifier.toPercentagex100,
          "When a troop is moving, accuracy drops by this modifier"
        )
      ) ++ accuracy.map: a =>
        CapabilityRowValue(
          CapabilityIcons.AccuracyModifier,
          s"Accuracy/Damage up to ${a.range} hexes",
          s"${a.accuracy.toPercentagex100} / ${a.damageModifier.toPercentagex100}",
          s"Accuracy % and damage % when shooting at an enemy who is ${a.range} hexes away"
        )

object AttackCapability:
  val None = AttackCapability(Nil, 0, 0, Nil, 0, true)

  def summarize(caps: List[AttackCapability]): List[AttackCapability] = caps
