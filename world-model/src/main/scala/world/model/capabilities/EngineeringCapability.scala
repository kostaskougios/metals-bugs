package world.model.capabilities

import world.model.Types.DistanceInHexes

final case class EngineeringCapability(workPerTurn: Int, range: DistanceInHexes, isEmpty: Boolean = false) extends Capability:
  override def name    = "Engineering"
  override def asTable = List(
    CapabilityRowValue(CapabilityIcons.EngineeringWork, "Work Per Turn", workPerTurn, "How quickly this engineer works"),
    CapabilityRowValue(CapabilityIcons.WorkRange, "Range (hexes)", range, "The maximum range (in hexes) this engineer can work on construction sites")
  )

object EngineeringCapability:
  val None = EngineeringCapability(0, 0, true)

  def summarize(caps: List[EngineeringCapability]): EngineeringCapability = EngineeringCapability(
    caps.map(_.workPerTurn).sum,
    caps.map(_.range).maxOption.getOrElse(0)
  )

  val MinEngineering           = EngineeringCapability(10, 2)
  val MinIndustrialEngineering = EngineeringCapability(20, 4)
