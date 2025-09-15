package world.model

import org.easygame.model.ColorRGBA
import org.easygame.model.EasyGameModelBuilders.*
import org.easygame.model.Model
import org.easygame.model.TextureDef
import org.easygame.model.Vector3d
import world.generator.PreRecordedRandomNumberGenerator
import world.generator.RandomNumberGenerator
import world.generator.RecordingRandomNumberGenerator
import world.model.ResourceDef.Iron
import world.model.ResourceDef.Stone
import world.model.ResourceDef.Wood
import world.model.Types.*
import world.model.capabilities.*
import world.model.design.*
import world.model.missions.Mission
import world.model.missions.Missions
import world.model.notifications.Notification
import world.model.ordnance.OrdnanceDef

object WorldBuilders:
  def replayTime(time: Int = 0) = ReplayTime(time)
  def troopsGame(
      id: String = "game-id",
      time: ReplayTime = replayTime(0),
      map: Map3D = map3D() + mud(Coords(1, 1, 1)),
      diMap: DesignInstancesMap = DesignInstancesMap.Empty,
      players: Seq[Player] = Seq(humanPlayer()),
      battleground: Battleground = Battleground.Empty
  ) = TroopsGame(
    id,
    time,
    map,
    diMap,
    players,
    battleground
  )

  def water(coords: Coords = Coords.Zero, objectsOnTop: List[SurfaceObject] = Nil) = hex(coords, HexDef.Water, objectsOnTop)
  def grass(coords: Coords = Coords.Zero, objectsOnTop: List[SurfaceObject] = Nil) = hex(coords, HexDef.Grass, objectsOnTop)
  def mud(coords: Coords = Coords.Zero, objectsOnTop: List[SurfaceObject] = Nil)   = hex(coords, HexDef.Mud, objectsOnTop)
  def hex(coords: Coords = Coords.Zero, hexDef: HexDef = hexDef(1, "grass", isGrass = true), objectsOnTop: List[SurfaceObject] = Nil) =
    if hexDef.model == null then hexDef.model = realHexDefModel
    Hex(coords, hexDef, objectsOnTop)

  def coords(x: Int = 1, y: Int = 1, z: Int = 1): Coords = Coords(x, y, z)
  def coordsXZ(x: Int = 1, y: Int = 2)                   = CoordsXZ(x, y)

  def map3D(
      maxX: Int = 10,
      maxZ: Int = 10,
      hexes: Hex*
  ): Map3D = Map3D(maxX, maxZ, hexes)

  def playerRef(id: String = "player-1-id") = PlayerRef(id)

  def humanPlayer(
      id: String = "player-1-id",
      name: String = "player-1",
      color1: ColorRGBA = ColorRGBA.Blue,
      color2: ColorRGBA = ColorRGBA.Green,
      availableParts: Seq[PartDef] = Nil,
      availableItems: List[OrdnanceDef] = Nil,
      loadConfigs: List[LoadConfig] = Nil,
      manufactureConfigs: List[ManufactureConfig] = Nil,
      routes: List[Route] = Nil,
      designs: Seq[Design] = Nil,
      allies: Set[PlayerRef] = Set.empty,
      missions: Missions = Missions.Empty,
      notifications: List[Notification] = Nil,
      money: Money = 1000
  ) = HumanPlayer(
    id,
    name,
    color1,
    color2,
    availableParts,
    availableItems,
    loadConfigs,
    manufactureConfigs,
    routes,
    designs,
    allies,
    missions,
    notifications,
    money
  )

  def designInstance(
      id: Int = 1,
      name: String = "di-name",
      player: PlayerRef = PlayerRef("player-id"),
      rootPartInstance: PartInstance = partInstance(),
      coords: Coords = coords(1, 1, 1),
      facing: Direction = Direction.E,
      movements: List[Movement] = Nil,
      movementBlockedTime: ReplayTime = ReplayTime.Never,
      route: Option[ActiveRoute] = None
  ) =
    DesignInstance(id, name, player, rootPartInstance, coords, facing, movements, movementBlockedTime, route)

  def partInstance(
      id: Int = 1,
      occupyingSlot: String = Slot.StartSlotName,
      partDef: PartDef = partDef(),
      color1Override: Option[ColorRGBA] = None,
      color2Override: Option[ColorRGBA] = None,
      children: Seq[PartInstance] = Nil,
      load: Load = Load.Empty,
      position: Vector3d = Vector3d.Zero,
      rotation: Vector3d = Vector3d.Zero,
      detachedFromParent: Boolean = false,
      visible: Boolean = true,
      damage: Double = 0,
      workProgress: WorkProgress = WorkProgress(),
      supplying: List[Supplying] = Nil,
      workDone: Double = partDef().cost.work,
      orders: Orders = orders()
  ) = PartInstance(
    id,
    occupyingSlot,
    partDef,
    color1Override,
    color2Override,
    children,
    load,
    position,
    rotation,
    detachedFromParent,
    visible,
    damage,
    workProgress,
    supplying,
    workDone,
    orders
  )

  def orders(
      markToFix: Boolean = false,
      attackOrder: AttackOrder = AttackOrder.Closest,
      attackPart: AttackPart = AttackPart.Body,
      lastTarget: Option[DiPiRef] = None,
      logisticsPriority: Option[Int] = None,
      building: Option[Building] = None,
      manufacture: Manufacture = Manufacture.Empty
  ) =
    Orders(markToFix, attackOrder, attackPart, lastTarget, logisticsPriority, building, manufacture)

  def manufacture(
      config: Option[ManufactureConfigRef] = None,
      orders: List[ManufactureOrder] = Nil
  ) = Manufacture(
    config,
    orders
  )
  def partInstanceRef(id: Int = 1) = PartInstanceRef(id)

  def movement(to: Coords = coords(), cost: Double = 0.1) = Movement(to, cost)

  def part(
      id: Int = 1,
      occupyingSlot: String = "start",
      partDef: PartDef = ChassisDef.MkI,
      rotation: Vector3d = Vector3d.Zero,
      loadConfig: Option[LoadConfigRef] = None,
      color1Override: Option[ColorRGBA] = None,
      color2Override: Option[ColorRGBA] = None,
      children: Seq[Part] = Nil
  ) = Part(
    id,
    occupyingSlot,
    partDef,
    rotation,
    loadConfig,
    color1Override,
    color2Override,
    children
  )
  def design(id: Int = 1, name: String = "test design 1", rootPart: Option[Part] = None) = Design(id, name, rootPart)
  def chassisDef(
      id: Int = 1,
      name: String = "chassis-def",
      modelName: String = "chassis-model",
      armourCapability: ArmourCapability = ArmourCapability.None,
      fuelLoadCapability: FuelLoadCapability = FuelLoadCapability.None,
      carryCapability: CarryCapability = CarryCapability.None,
      buildCost: BuildCost = buildCost(),
      techLevel: Int = 1,
      scale: Vector3d = Vector3d.One,
      mapDPosition: Vector3d = Vector3d.Zero
  ) = ChassisDef(
    id,
    name,
    modelName,
    armourCapability,
    fuelLoadCapability,
    carryCapability,
    buildCost,
    techLevel,
    scale,
    mapDPosition
  )

  def buildCost(
      resources: List[ResourceCost] = Nil,
      work: Double = 1,
      money: Money = 2
  ) = BuildCost(
    resources,
    work,
    money
  )

  def resourceCostList(wood: Double, stone: Double, iron: Double, coal: Double) =
    List(ResourceCost(Wood, wood), ResourceCost(Stone, stone), ResourceCost(Iron, iron), ResourceCost(ResourceDef.Coal, coal)).filter(_.cost > 0)

  def resourceCost(resource: ResourceDef = ResourceDef.Wood, cost: Double = 1) = ResourceCost(resource, cost)

  def armourCapability(againstSoftAttack: Int = 10, againstHardAttack: Int = 20) = ArmourCapability(againstSoftAttack, againstHardAttack)
  def attackCapability(
      ordnance: List[OrdnanceDef] = List(ordnanceDef()),
      fireRate: Int = 3,
      minDistance: Int = 4,
      accuracy: List[AccuracyPerDistance] = Nil,
      // accuracy modifiers modify accuracy by 0..1, where 1 is 100% chance of hitting target
      movingAccuracyModifier: Double = 0.5
  ) =
    AttackCapability(ordnance, fireRate, minDistance, accuracy, movingAccuracyModifier)
  def fuelCapability(fuel: Int = 10)                                             = FuelLoadCapability(fuel)
  def moveCapability(offRoadSpeed: Int = 10, onRoadSpeed: Int = 20)              = MoveCapability(offRoadSpeed, onRoadSpeed)
  def drillCapability(drillingSpeedPerResource: Map[ResourceDef, GatherSpeed] = Map.empty, range: DistanceInHexes = 1) =
    GatherCapability(drillingSpeedPerResource, range)

  def economyCapability(collectMoneySpeed: Money = 0.1) = EconomyCapability(collectMoneySpeed)

  def manufacturingCapability(manufacturingSpeed: ManufactureSpeed) = ManufacturingCapability(manufacturingSpeed)

  def designInstancesMap(dis: DesignInstance*) = DesignInstancesMap(dis)

  def engineeringCapability(workPerTurn: Int = 10, rangeInHexes: Int = 2) = EngineeringCapability(workPerTurn, rangeInHexes)

  case class PartDefTest(
      id: Int,
      name: String,
      modelName: String,
      override val armourCapability: ArmourCapability,
      override val attackCapability: AttackCapability,
      override val moveCapability: MoveCapability,
      override val engineeringCapability: EngineeringCapability,
      override val carryCapability: CarryCapability,
      override val logisticsCapability: LogisticsCapability,
      override val gatherCapability: GatherCapability,
      override val economyCapability: EconomyCapability,
      override val manufacturingCapability: ManufacturingCapability,
      cost: BuildCost,
      techLevel: Int,
      scale: Vector3d = Vector3d.One,
      canBePainted: Boolean = true,
      slotType: SlotType = SlotType.Chassis,
      designerPanelScale: Double = 1,
      override val isWeapon: Boolean = false,
      override val isTrack: Boolean = false,
      override val isBody: Boolean = true,
      isStaticBuilding: Boolean = false
  ) extends PartDef

  private def defaultPartDefModel = model("test-part-def", children = Seq(model("col")))
  def partDef(
      id: Int = 1,
      name: String = "test-part-def",
      armourCapability: ArmourCapability = ArmourCapability.None,
      attackCapability: AttackCapability = AttackCapability.None,
      moveCapability: MoveCapability = MoveCapability.None,
      engineeringCapability: EngineeringCapability = EngineeringCapability.None,
      carryCapability: CarryCapability = CarryCapability.None,
      logisticsCapability: LogisticsCapability = LogisticsCapability.None,
      drillCapability: GatherCapability = GatherCapability.None,
      economyCapability: EconomyCapability = EconomyCapability.None,
      manufacturingCapability: ManufacturingCapability = ManufacturingCapability.None,
      cost: BuildCost = buildCost(),
      techLevel: Int = 1,
      scale: Vector3d = Vector3d.One,
      slotType: SlotType = SlotType.Chassis,
      model: Model = defaultPartDefModel,
      slots: List[Slot] = Nil,
      isWeapon: Boolean = false,
      isTrack: Boolean = false,
      isBody: Boolean = true,
      isStaticBuilding: Boolean = false
  ) =
    val p =
      PartDefTest(
        id,
        name,
        "x",
        armourCapability,
        attackCapability,
        moveCapability,
        engineeringCapability,
        carryCapability,
        logisticsCapability,
        drillCapability,
        economyCapability,
        manufacturingCapability,
        cost,
        techLevel,
        scale,
        slotType = slotType,
        isWeapon = isWeapon,
        isTrack = isTrack,
        isBody = isBody,
        isStaticBuilding = isStaticBuilding
      )
    p.model = model
    p.slots = slots
    p

  def machinegunDef(
      id: Int = 1,
      name: String = "test-machinegun-def",
      modelName: String = "test-model-name",
      attackCapability: AttackCapability = AttackCapability.None,
      armourCapability: ArmourCapability = ArmourCapability.None,
      cost: BuildCost = buildCost(),
      techLevel: Int = 1,
      scale: Vector3d = Vector3d.One,
      canBePainted: Boolean = true,
      model: Model = defaultPartDefModel,
      slots: List[Slot] = Nil
  ) =
    val p = MachinegunDef(
      id,
      name,
      modelName,
      attackCapability,
      armourCapability,
      cost,
      techLevel,
      scale,
      canBePainted
    )
    p.model = model
    p.slots = slots
    p

  def replay(
      rng: RandomNumberGenerator = RecordingRandomNumberGenerator()
  ) = Replay(
    rng
  )

  def load(
      fuelAmount: Double = 0,
      items: List[ItemLoad] = Nil,
      loadConfig: Option[LoadConfigRef] = None
  ) = Load(
    fuelAmount,
    items,
    loadConfig
  )

  def loadConfig(
      id: Int = 1, // unique per player
      name: String = "test load config",
      ordnanceConfigs: List[ItemLoadConfig] = Nil
  ) = LoadConfig(
    id, // unique per player
    name,
    ordnanceConfigs
  )

  def manufactureConfig(
      id: Int = 1, // unique per player
      name: String = "test manufacture config",
      orders: List[ManufactureOrder] = Nil
  ) = ManufactureConfig(
    id,
    name,
    orders
  )

  def manufactureOrder(item: ItemLike[?] = ordnanceDef(), max: Int = 10) = ManufactureOrder(item, max)

  def ordnanceConfig(item: ItemLike[?] = ordnanceDef(), max: Int = 10) = ItemLoadConfig(item, max)

  def itemLoad(
      item: ItemLike[?] = ordnanceDef(),
      count: Double = 0,
      max: Int = 0
  ) = ItemLoad(
    item,
    count,
    max
  )

  def slot(
      nodeName: String = "slot-test-node",
      slotTypes: List[SlotType] = Nil,
      facing: SlotFacing = SlotFacing.None,
      position: Vector3d = Vector3d.Zero,
      rotation: Vector3d = Vector3d.Zero,
      scale: Vector3d = Vector3d.One,
      deactivateSlots: List[String] = Nil
  ) =
    Slot(nodeName, slotTypes, facing, position, rotation, scale, deactivateSlots)

  def tree(id: String = "tree-1", variant: Int = 1, yRotation: Double = 0.1) = Tree(id, variant, yRotation)

  def designInstanceRef(id: Int = 1) = DesignInstanceRef(id)

  def ordnanceDef(
      id: Int = 1,
      name: String = "test-ordnance",
      softAttack: DamagePerHit = 75,
      hardAttack: DamagePerHit = 5,
      spaceOccupied: Capacity = 0.15,
      speed: SpeedInWorldCoordsPerFrame = 1,
      modelName: String = OrdnanceDef.PlaceHolderModel,
      explosionDef: ExplosionDef = ExplosionDef.Standard,
      minRequiredSupply: Int = 100,  // below the minimum the troop should have a "low supply" icon
      maxRequiredSupply: Int = 1000, // the troop should not load more than this and it should unload any ordnance over this max
      icon: TextureDef = textureDef(),
      cost: BuildCost = buildCost()
  ) = OrdnanceDef(id, name, softAttack, hardAttack, spaceOccupied, speed, modelName, explosionDef, minRequiredSupply, maxRequiredSupply, icon, cost)

  def firedOrdnance(
      id: Int = 1,
      shooter: DesignInstanceRef = designInstanceRef(1),
      shooterCoordsAtTimeOfShoot: Coords = coords(),
      shotByAttackCapability: AttackCapability = attackCapability(),
      targetDi: DesignInstanceRef = designInstanceRef(2),
      ordnanceDef: OrdnanceDef = ordnanceDef(),
      position: Vector3d = Vector3d.Zero,
      targetPosition: Vector3d = Vector3d.One,
      speed: Vector3d = Vector3d(0.1, 0.1, 0.1),
      rotation: Vector3d = Vector3d.Zero,
      firedTime: ReplayTime = ReplayTime(500),
      remainingDistanceToTravel: Double = 1000
  ) = FiredOrdnance(
    id,
    shooter,
    shooterCoordsAtTimeOfShoot,
    shotByAttackCapability,
    targetDi,
    ordnanceDef,
    position,
    targetPosition,
    speed,
    rotation,
    firedTime,
    remainingDistanceToTravel
  )
  def preRecordedRandomNumberGenerator(numbers: Array[Double] = Array.fill(100)(1)) = PreRecordedRandomNumberGenerator(numbers)
  def preRecordedRandomNumberGeneratorWith(numbers: Double*)                        = PreRecordedRandomNumberGenerator(numbers.toArray)

  def accuracyPerDistance(
      accuracy: Double = 1,       // 0 to 1
      damageModifier: Double = 1, // 0 to 1
      range: DistanceInHexes = 100
  ) = AccuracyPerDistance(
    accuracy,
    damageModifier,
    range
  )

  def attackCap(
      player: Player = humanPlayer(),
      attackerDiRef: DesignInstanceRef = designInstanceRef(),
      attackerPiRef: PartInstanceRef = partInstanceRef(),
      cap: AttackCapability = attackCapability(),
      nearByXZ: Set[CoordsXZ] = Set.empty
  ) =
    AttackCap(player, attackerDiRef, attackerPiRef, cap, nearByXZ)

  private def realHexDefModel = model(children =
    Seq(
      // taken from real hexdef model
      model(
        "col",
        Vector3d(2.0816499565756708e-12, 3.8938100337982178, 0.0),
        Vector3d(-0.0, 0.0, 0.0),
        Vector3d(1.0, 1.0, 1.0),
        Some(Vector3d(25.482200622558594, 6.752379894256592, 26.46969985961914))
      )
    )
  )

  def hexDef(
      id: Byte = 1,
      name: String = "Hex Name",
      modelName: String = "hexdef-model",
      icon: TextureDef = HexIcons.Grass,
      color: ColorRGBA = ColorRGBA.Green,
      isWater: Boolean = false,
      isUndefined: Boolean = false,
      isGrass: Boolean = false,
      isMud: Boolean = false,
      moveCost: Double = 1,
      model: Model = realHexDefModel
  ) =
    val h = HexDef(id, name, modelName, icon, color, isWater, isUndefined, isGrass, isMud, moveCost)
    h.model = model
    h

  def logisticsCapability(
      range: DistanceInHexes = 2,
      supplySpeed: Capacity = 20
  ) = LogisticsCapability(
    range,
    supplySpeed
  )

  def carryCapability(capacity: Capacity = 10, logisticsPriority: Int = 100) = CarryCapability(capacity, logisticsPriority)

  def logisticsCap(
      supplier: DesignInstanceRef = designInstanceRef(1),
      supplierPart: PartInstanceRef = partInstanceRef(2),
      cap: LogisticsCapability = logisticsCapability()
  ) = LogisticsCap(
    supplier,
    supplierPart,
    cap
  )

  def target(
      di: DesignInstance = designInstance(),
      pi: PartInstance = partInstance(),
      shooterPiPosition: Vector3d = vector3d(),
      targetPiPosAfterMoving: Vector3d = vector3d()
  ) =
    TargetCalc(di, pi, shooterPiPosition, targetPiPosAfterMoving)

  def missions(
      active: List[Mission] = Nil,
      completed: List[Mission] = Nil
  ) = Missions(
    active,
    completed
  )
  def mission(
      id: Int = 1,
      isCompleted: Boolean = false,
      completedAtTurn: Int = -1,
      completedAtTick: Long = -1,
      updateStatePerTurnF: (player: HumanPlayer, troopsGame: TroopsGame) => TroopsGame = (_, tg) => tg
  ) =
    DummyMission(id, isCompleted, completedAtTurn, completedAtTick, updateStatePerTurnF)

  def notification(
      id: Int = 1,
      title: String = "test notification title",
      description: String = "test notification description",
      sound: Option[String] = None
  ) =
    Notification(id, title, description, sound)

  def coal(coordsXZ: CoordsXZ = coordsXZ(), quantity: Double = 100) = Coal(coordsXZ, quantity)

  def route(
      id: Int = 1, // unique per player
      name: String = "test-route",
      waypoints: List[Waypoint] = Nil
  ) = Route(
    id,
    name,
    waypoints
  )

  def activeRoute(routeRef: RouteRef = RouteRef(1), nextWaypoint: CoordsXZ = coordsXZ()) = ActiveRoute(routeRef, nextWaypoint)
