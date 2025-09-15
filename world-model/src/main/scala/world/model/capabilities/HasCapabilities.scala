package world.model.capabilities

trait HasCapabilities:
  def armourCapability: ArmourCapability                     = ArmourCapability.None
  def activeArmourCapability: ArmourCapability               = armourCapability
  def attackCapability: AttackCapability                     = AttackCapability.None
  def activeAttackCapability: AttackCapability               = attackCapability
  def carryCapability: CarryCapability                       = CarryCapability.None
  def activeCarryCapability: CarryCapability                 = carryCapability
  def engineeringCapability: EngineeringCapability           = EngineeringCapability.None
  def activeEngineeringCapability: EngineeringCapability     = engineeringCapability
  def fuelLoadCapability: FuelLoadCapability                 = FuelLoadCapability.None
  def activeFuelLoadCapability: FuelLoadCapability           = fuelLoadCapability
  def logisticsCapability: LogisticsCapability               = LogisticsCapability.None
  def activeLogisticsCapability: LogisticsCapability         = logisticsCapability
  def moveCapability: MoveCapability                         = MoveCapability.None
  def activeMoveCapability: MoveCapability                   = moveCapability
  def gatherCapability: GatherCapability                     = GatherCapability.None
  def activeGatherCapability: GatherCapability               = gatherCapability
  def economyCapability: EconomyCapability                   = EconomyCapability.None
  def activeEconomyCapability: EconomyCapability             = economyCapability
  def manufacturingCapability: ManufacturingCapability       = ManufacturingCapability.None
  def activeManufacturingCapability: ManufacturingCapability = manufacturingCapability

  def capabilities: List[Capability] =
    List(
      armourCapability,
      attackCapability,
      carryCapability,
      engineeringCapability,
      fuelLoadCapability,
      logisticsCapability,
      moveCapability,
      gatherCapability,
      economyCapability,
      manufacturingCapability
    ).filterNot(_.isEmpty)

  def hasMoveCapability: Boolean          = moveCapability.nonEmpty
  def hasLogisticsCapability: Boolean     = activeLogisticsCapability.nonEmpty
  def hasCarryCapability                  = activeCarryCapability.nonEmpty
  def hasAttackCapability: Boolean        = activeAttackCapability.nonEmpty
  def hasEngineeringCapability: Boolean   = activeEngineeringCapability.nonEmpty
  def hasGatherCapability: Boolean        = activeGatherCapability.nonEmpty
  def hasManufacturingCapability: Boolean = activeManufacturingCapability.nonEmpty
