package world.model.capabilities

import world.model.Hex
import world.model.Types.DistanceInHexes

/** How many hexes per turn it can move
  */
case class MoveCapability(offRoadSpeed: DistanceInHexes, onRoadSpeed: DistanceInHexes, isEmpty: Boolean = false) extends Capability:
  override def name = "Move"

  // how many hexes of this type can it move per turn
  def movesHexesPerTurnOn(h: Hex): Double =
    if h.isWater then 0
    else
      // TODO: Roads
      offRoadSpeed.toDouble / h.moveCost

  override def asTable = List(
    CapabilityRowValue(CapabilityIcons.OffRoadSpeed, "Off Road Speed", offRoadSpeed, "Max speed off road"),
    CapabilityRowValue(CapabilityIcons.OnRoadSpeed, "On Road Speed", onRoadSpeed, "Max speed on road")
  )
  def canMove: Boolean = offRoadSpeed > 0 || onRoadSpeed > 0

object MoveCapability:
  val None = MoveCapability(0, 0, true)

  def summarize(caps: Seq[MoveCapability]): MoveCapability =
    MoveCapability(caps.map(_.offRoadSpeed).minOption.getOrElse(0), caps.map(_.onRoadSpeed).minOption.getOrElse(0))

  val Empty = MoveCapability(0, 0)

  val TrackedMoveCapability     = MoveCapability(
    5,
    8
  )
  val TrackedMoveCapabilityPlus = MoveCapability(
    8,
    12
  )
  val WheeledMoveCapability     = MoveCapability(
    3,
    10
  )
