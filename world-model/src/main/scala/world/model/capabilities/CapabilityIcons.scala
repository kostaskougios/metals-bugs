package world.model.capabilities

import org.easygame.model.TextureDef

object CapabilityIcons:
  val DefenceVsSoftAttack = TextureDef("res://assets/images/defence-vs-soft-attack.png")
  val DefenceVsHardAttack = TextureDef("res://assets/images/defence-vs-hard-attack.png")
  val SoftAttack          = TextureDef("res://assets/images/soft-attack.png")
  val HardAttack          = TextureDef("res://assets/images/hard-attack.png")
  val SpaceOccupied       = TextureDef("res://assets/images/space-occupied-per-ordnance.png")
  val Capacity            = TextureDef("res://assets/images/carry-capacity.png")
  val FireRate            = TextureDef("res://assets/images/fire-rate.png")
  val MinDistance         = TextureDef("res://assets/images/min-distance.png")
  val MaxDistance         = TextureDef("res://assets/images/max-distance.png")
  val AccuracyModifier    = TextureDef("res://assets/images/accuracy.png")
  val Fuel                = TextureDef("res://assets/images/fuel.png")
  val OffRoadSpeed        = TextureDef("res://assets/images/off-road-speed.png")
  val OnRoadSpeed         = TextureDef("res://assets/images/on-road-speed.png")
  val EngineeringWork     = TextureDef("res://assets/images/engineering-work.png")
  val WorkRange           = TextureDef("res://assets/images/work-range.png")
  val Money               = TextureDef("res://assets/icons/money-64x64.png")
  val ManufacturingSpeed  = TextureDef("res://assets/icons/manufacturing-speed-64x64.png")
  val Supply              = TextureDef("res://assets/images/receive-send-supplies.png")
  val SupplySpeed         = TextureDef("res://assets/images/supply-speed.png")

  val All = List(
    DefenceVsSoftAttack,
    DefenceVsHardAttack,
    HardAttack,
    SoftAttack,
    FireRate,
    MinDistance,
    MaxDistance,
    Fuel,
    OffRoadSpeed,
    OnRoadSpeed,
    EngineeringWork,
    WorkRange,
    SpaceOccupied,
    Capacity,
    AccuracyModifier,
    Supply,
    SupplySpeed,
    Money,
    ManufacturingSpeed
  )
