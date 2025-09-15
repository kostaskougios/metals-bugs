package world.model.capabilities

/** capabilities should not be altered for a part instance, they are effectively enums that are stored as such
  */
trait Capability:
  def name: String
  def isEmpty: Boolean
  def asTable: List[CapabilityRow]

  def nonEmpty: Boolean = !isEmpty

object Capability:
  def summarize(l: List[Capability]): List[Capability] =
    l.groupBy(_.name)
      .flatMap:
        case ("Armour", caps: List[ArmourCapability] @unchecked)               => List(ArmourCapability.summarize(caps))
        case ("Attack", caps: List[AttackCapability] @unchecked)               => AttackCapability.summarize(caps)
        case ("Fuel Capacity", caps: List[FuelLoadCapability] @unchecked)      => List(FuelLoadCapability.summarize(caps))
        case ("Move", caps: List[MoveCapability] @unchecked)                   => List(MoveCapability.summarize(caps))
        case ("Engineering", caps: List[EngineeringCapability] @unchecked)     => List(EngineeringCapability.summarize(caps))
        case ("Carry", caps: List[CarryCapability] @unchecked)                 => List(CarryCapability.summarize(caps))
        case ("Logistics", caps: List[LogisticsCapability] @unchecked)         => List(LogisticsCapability.summarize(caps))
        case ("Gather", caps: List[GatherCapability] @unchecked)               => List(GatherCapability.summarize(caps))
        case ("Economy", caps: List[EconomyCapability] @unchecked)             => List(EconomyCapability.summarize(caps))
        case ("Manufacturing", caps: List[ManufacturingCapability] @unchecked) => List(ManufacturingCapability.summarize(caps))
        case x                                                                 => throw IllegalStateException(s"Unknown : $x")
      .toList
