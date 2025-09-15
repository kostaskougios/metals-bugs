package world.model.capabilities

import world.model.Types.Capacity

/** A part that can carry fuel
  */
case class FuelLoadCapability(fuel: Capacity, isEmpty: Boolean = false) extends Capability:
  override def name                    = "Fuel Capacity"
  def *(f: Double): FuelLoadCapability = copy(fuel = fuel * f)
  override def asTable                 = List(
    CapabilityRowValue(CapabilityIcons.Fuel, "Can carry fuel", fuel, "How much fuel this can carry")
  )

object FuelLoadCapability:
  val None = FuelLoadCapability(0, true)

  def summarize(caps: List[FuelLoadCapability]): FuelLoadCapability = FuelLoadCapability(caps.map(_.fuel).sum)

  val Barrel = FuelLoadCapability(100)
