package world.model.design

enum SlotType(val canAttachPart: Boolean):

  // vehicle based
  case Chassis         extends SlotType(true)
  case Track           extends SlotType(true)
  case Truck           extends SlotType(true)
  case Fuel            extends SlotType(true)
  case Turret          extends SlotType(true)
  case TurretBase      extends SlotType(true)
  case Crane           extends SlotType(true)
  case IndustrialCrane extends SlotType(true)
  case Gun             extends SlotType(true)
  case Machinegun      extends SlotType(true)
  case Cargo           extends SlotType(true)
  // hex based
  case Fortification   extends SlotType(true)
  case BuildingBase    extends SlotType(true)
  case Building        extends SlotType(true)
  case Drill           extends SlotType(true)

  // armour plates
  case TrackArmourPlate extends SlotType(true)

  // capabilities
  case BuildRay extends SlotType(false)
  case Firing   extends SlotType(false)

object SlotType:
  val FiringNodeName = "firing"
  val Weapons        = Set(SlotType.Gun, SlotType.Machinegun)
