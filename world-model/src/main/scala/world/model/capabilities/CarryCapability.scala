package world.model.capabilities

import world.model.Types.Capacity

final case class CarryCapability(capacity: Capacity, logisticsPriority: Int, isEmpty: Boolean = false) extends Capability:
  override def name        = "Carry"
  override def asTable     = List(
    CapabilityRowValue(
      CapabilityIcons.Capacity,
      "Capacity",
      capacity,
      s"How much this can carry. I.e. if 'space needed' of an ordnance is 2, then this can carry $capacity/2 of this type of ordnance"
    )
  )
  def hasCapacity: Boolean = capacity > 0

  def *(m: Double) = copy(capacity = (capacity * m).toInt)

object CarryCapability:
  val None = CarryCapability(0, 0, true)

  val DefaultTroopLogisticsPriority                           = 10
  val DefaultCargoLogisticsPriority                           = 7 // can be supplied from resource gatherers and warehouses and can supply troops
  val ChassisCarry                                            = CarryCapability(1000, DefaultTroopLogisticsPriority)
  val SupplyDepotCarry                                        = CarryCapability(100000, 5)
  val TurretCarryLow                                          = CarryCapability(5, DefaultTroopLogisticsPriority)
  val TurretCarryHigh                                         = CarryCapability(10, DefaultTroopLogisticsPriority)
  val ProductionBuildingsCarryMin                             = CarryCapability(1000, 1)
  def summarize(caps: List[CarryCapability]): CarryCapability = CarryCapability(caps.map(_.capacity).sum, caps.map(_.logisticsPriority).maxOption.getOrElse(0))
