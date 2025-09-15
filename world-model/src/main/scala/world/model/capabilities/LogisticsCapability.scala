package world.model.capabilities

import game.utils.to2DigitDecimalPointString
import world.model.Types.Capacity
import world.model.Types.DistanceInHexes

final case class LogisticsCapability(
    range: DistanceInHexes,
    supplySpeed: Capacity, /* how much Capacity can be carried by 1 replay step */
    isEmpty: Boolean = false
) extends Capability:
  override def name    = "Logistics"
  override def asTable = List(
    CapabilityRowValue(CapabilityIcons.WorkRange, "Range (hexes)", range, "The range (in hexes) that this part can supply others"),
    CapabilityRowValue(CapabilityIcons.SupplySpeed, "Supply Speed", supplySpeed.to2DigitDecimalPointString, "The speed this part can supply others")
  )

  def withRange(r: DistanceInHexes): LogisticsCapability = copy(range = r)

object LogisticsCapability:
  val None = LogisticsCapability(0, 0, true)

  val Default        = LogisticsCapability(2, 0.5)
  val SupplyDepotMin = LogisticsCapability(4, 2)

  def summarize(caps: List[LogisticsCapability]): LogisticsCapability =
    LogisticsCapability(
      caps.map(_.range).maxOption.getOrElse(0),
      caps.map(_.supplySpeed).maxOption.getOrElse(0.0)
    )
