package world.model

import game.model.Id
import game.model.distinctById
import monocle.syntax.all.*
import org.easygame.maths.MathExt.max
import org.easygame.model.*
import world.model.capabilities.*
import world.model.design.SlotType
import world.model.ordnance.OrdnanceDef

case class DesignInstance(
    id: Int /* unique for the game */,
    name: String,
    player: PlayerRef,
    rootPartInstance: PartInstance,
    coords: Coords,
    facing: Direction = Direction.E,
    // head is the last movement, `last` contains the starting coords, i.e. Movement(Coords(61,3,22),1.0),Movement(Coords(61,3,21),0.8),Movement(Coords(61,3,20),0.6),Movement(Coords(60,3,19),0.4),Movement(Coords(60,3,18),0.2),Movement(Coords(59,3,17),0.0)
    movements: List[Movement] = Nil,
    movementBlockedTime: ReplayTime = ReplayTime.Never,
    route: Option[ActiveRoute] = None
) extends Id[Int, DesignInstance]:
  export rootPartInstance.thisAndChildrenDeep
  export rootPartInstance.parentsOf
  export rootPartInstance.trace
  export rootPartInstance.partThatRotatesWhenFiring
  export rootPartInstance.worldPositionRotationScaleOf
  export rootPartInstance.relativePositionOfPartFromThisPart
  export rootPartInstance.findByRef
  export rootPartInstance.findById
  export rootPartInstance.getById
  export rootPartInstance.ref
  export rootPartInstance.refOpt
  export rootPartInstance.notDestroyedPartsIncludingThisIfNotDestroyed
  export rootPartInstance.renderContinuousOnMap
  export rootPartInstance.position
  export rootPartInstance.rotation
  export rootPartInstance.isStaticBuilding
  export rootPartInstance.damagedNotMarkedToFix

  def withId(id: Int): DesignInstance               = copy(id = id)
  def withPlayer(player: PlayerRef): DesignInstance = copy(player = player)
  def toRef: DesignInstanceRef                      = DesignInstanceRef(id)

  def moving(time: ReplayTime, coords: Coords, facingMovements: Seq[Movement], pos: Vector3d, movements: List[Movement], isBlocked: Boolean): DesignInstance =
    val newFacing = if facingMovements.sizeIs > 1 then calcFacing(facingMovements) else facing
    copy(
      coords = coords,
      facing = newFacing,
      rootPartInstance = rootPartInstance.withRotation(newFacing.rotationVectorForFacing).withPosition(pos),
      movements = movements,
      movementBlockedTime = if isBlocked then if isMovementBlocked then movementBlockedTime else time else ReplayTime.Never
    )

  def isMovementBlocked: Boolean        = movementBlockedTime != ReplayTime.Never
  def movementUnblocked: DesignInstance = copy(movementBlockedTime = ReplayTime.Never)

  def isRoot(pi: PartInstance): Boolean = pi.id == rootPartInstance.id
  def hasLogisticsCapability: Boolean   = thisAndChildrenDeep.exists(_.hasLogisticsCapability)
  def hasDrillCapability: Boolean       = thisAndChildrenDeep.exists(_.hasGatherCapability)

  def pisThatUse(lc: LoadConfigRef): Seq[PartInstance]        = thisAndChildrenDeep.filter(_.load.loadConfig.exists(_ == lc))
  def pisThatUse(lc: ManufactureConfigRef): Seq[PartInstance] = thisAndChildrenDeep.filter(_.orders.manufacture.config.exists(_ == lc))

  def partInstancesWithLoad: Seq[PartInstance]                       = rootPartInstance.thisAndChildrenDeep.filter(_.load.nonEmpty)
  def partInstanceWithId(id: Int): PartInstance                      = rootPartInstance.getById(id)
  def withCoords(coords: Coords): DesignInstance                     = copy(coords = coords)
  def withCoords(x: Int, y: Int, z: Int): DesignInstance             = copy(coords = Coords(x, y, z))
  def loadFuelDiscardRemainingAmount(amount: Double): DesignInstance = loadFuel(amount)._1

  /** loads fuel and returns the remaining fuel if it could not load the full amount
    */
  def loadFuel(amount: Double): (DesignInstance, Double) =
    val fuelCarryingParts         = notDestroyedPartsIncludingThisIfNotDestroyed.filter(_.fuelLoadCapability.fuel > 0)
    val (remaining, updatedParts) = fuelCarryingParts.foldLeft((amount, List.empty[PartInstance])):
      case ((a, parts), p) =>
        val (newP, remaining) = p.loadFuel(a)
        (remaining, newP :: parts)
    val updatedDesign             = updatedParts.foldLeft(this): (di, p) =>
      di.copy(rootPartInstance = di.rootPartInstance.replaceInTree(p))
    (updatedDesign, remaining)

  def requireOrdnance: List[OrdnanceDef] =
    notDestroyedPartsIncludingThisIfNotDestroyed.map(_.activeAttackCapability).flatMap(_.ordnance).distinctById

  def loadItemIgnoreRemaining(item: ItemLike[?], amount: Int): DesignInstance = loadItem(item, amount)._1

  /** load ordnance and return the remaining amount if it couldn't load the full amount
    */
  def loadItem(item: ItemLike[?], amount: Double): (DesignInstance, Double) =
    notDestroyedPartsIncludingThisIfNotDestroyed.foldLeft((this, amount)):
      case ((di, remainingAmount), pi) =>
        if remainingAmount > 0 && pi.hasCarryCapability then
          val (updatedPi, updatedRemainingAmount) = pi.loadItem(item, remainingAmount)
          (di |+ updatedPi, updatedRemainingAmount)
        else (di, remainingAmount)

  def canLoadAtLeast1Item(item: ItemLike[?]): Boolean =
    notDestroyedPartsIncludingThisIfNotDestroyed.exists(_.canLoadAtLeast1Item(item))

  /** @return
    *   true if there are enough resources loaded in any part of this DI
    */
  def canSpend(costs: List[ResourceCost]): Boolean =
    costs.forall: cost =>
      notDestroyedPartsIncludingThisIfNotDestroyed.exists(_.canSpend(cost))

  def spend(costs: List[ResourceCost]): DesignInstance =
    val (remainingCosts, modifiedPis) = notDestroyedPartsIncludingThisIfNotDestroyed.foldLeft((costs, List.empty[PartInstance])):
      case ((costs, modifiedPis), pi) =>
        val toPay = costs.filter(pi.canSpend)
        if toPay.isEmpty then (costs, modifiedPis)
        else
          val remainingCosts = costs.filterNot(c1 => toPay.exists(c2 => c1 eq c2))
          (
            remainingCosts,
            pi.spend(toPay) :: modifiedPis
          )
    if remainingCosts.nonEmpty then
      throw IllegalStateException(s"Tried to spend $costs but couldn't spend all, remaining : $remainingCosts , for $toSummaryString")
    this |++ modifiedPis

  def withPosition(pos: Vector3d): DesignInstance = this.focus(_.rootPartInstance).modify(_.withPosition(pos))
  def withRotation(rot: Vector3d): DesignInstance = this.focus(_.rootPartInstance).modify(_.withRotation(rot))
  def withRotationX(xRot: Double): DesignInstance = this.focus(_.rootPartInstance.rotation).modify(_.withX(xRot))
  def withRotationZ(zRot: Double): DesignInstance = this.focus(_.rootPartInstance.rotation).modify(_.withZ(zRot))
  def positionToZero: DesignInstance              = withPosition(Vector3d.Zero)
  def rotationToZero: DesignInstance              = withRotation(Vector3d.Zero)

  def rotationSumDownToButNotIncluding(partInstance: PartInstance): Vector3d =
    rootPartInstance.parentsOf(partInstance).map(_.rotation).sumVectors

  def clearAllBuildingParts: DesignInstance                    = this |++ thisAndChildrenDeep.map(_.withBuilding(None))
  def buildingDeep: Seq[Building]                              = notDestroyedPartsIncludingThisIfNotDestroyed.flatMap(_.orders.building)
  def withMovements(movements: List[Movement]): DesignInstance =
    if this.movements.isEmpty && movements.isEmpty then this else copy(movements = movements)

  def clearMovements: DesignInstance = withMovements(Nil)

  def positionAsPerCoords: DesignInstance       = withPosition(coords.toWorldXYZ)
  def rotationVectorAsPerFacing: DesignInstance = withRotation(rotationVectorForFacing)

  def convertDestroyedToBuilding(pi: PartInstance): DesignInstance =
    if !pi.isDamagedOnlyThisPart then throw IllegalStateException("this shouldn't be called on non-destroyed PIs")

    // extra care when dealing with DI's position (=rootPartInstance.position) and the pi.position)
    val uPi = pi.convertDestroyedToBuilding
    val uDi = this |+ uPi
    uDi.positionAsPerCoords

  def |+(partInstance: PartInstance): DesignInstance =
    val pi = rootPartInstance.replaceInTree(partInstance)
    if pi.eq(rootPartInstance) then this else copy(rootPartInstance = pi)

  def |++(partInstances: Seq[PartInstance]): DesignInstance =
    if partInstances.isEmpty then this
    else
      partInstances
        .sortBy(_.id)
        .foldLeft(this): (di, pi) =>
          di |+ pi

  def isMoving: Boolean                               = movements.nonEmpty
  def move(movements: List[Movement]): DesignInstance =
    if movements.size == 1 then copy(movements = Nil) else facingFor(movements).copy(movements = movements).rotationVectorAsPerFacing

  def fullyBuild: DesignInstance =
    val pis = rootPartInstance.thisAndChildrenDeep.map(pi => pi.copy(workDone = pi.cost.work))
    this |++ pis

  def workDoneRatio: Double = thisAndChildrenDeep.map(_.workDone).sum / rootPartInstance.costDeep
  def isFullyBuild: Boolean = thisAndChildrenDeep.forall(_.isFullyBuildOnlyThisPart)

  def isTemp: Boolean                     = id < 0
  def isSame(di: DesignInstance): Boolean = id == di.id

  def face(f: Direction): DesignInstance                  = copy(facing = f)
  def facingFor(movements: Seq[Movement]): DesignInstance =
    if movements.sizeIs > 1 then face(calcFacing(movements))
    else this

  private def calcFacing(movements: Seq[Movement]): Direction =
    val mr   = movements.reverse
    val from = mr.head.to.toXZ
    val to   = mr.tail.head.to.toXZ
    from.facingFor(to)

  /** to be used by AI to navigate
    */
  def aiMoveTo(troopsGame: TroopsGame, targetCoords: Coords): DesignInstance =
    val n = navigationFor(troopsGame, Int.MaxValue, TargetCoordsNavStrategy(player, targetCoords))
    if n.pathExists(targetCoords) then
      val movements = n.navigateTo(targetCoords)
      withMovements(movements)
    else this

  lazy val activeMoveCapability: MoveCapability = rootPartInstance.partDef.moveRule.moveCapabilitySummary(rootPartInstance)
  def canMove: Boolean                          = activeMoveCapability.canMove
  def isMobileDesign: Boolean                   = thisAndChildrenDeep.exists(_.hasMoveCapability)

  def navigationFor(troopsGame: TroopsGame, steps: Int, navStrategy: NavStrategy = CostNavStrategy): Navigation =
    Navigation(troopsGame, coords, activeMoveCapability, navStrategy, steps)

  /** @return
    *   The rotation vector for the current facing
    */
  def rotationVectorForFacing: Vector3d = facing.rotationVectorForFacing

  def rotatePartToFace(pi: PartInstance, faceTarget: Vector3d): PartInstance =
    val partParentsRotation = rotationSumDownToButNotIncluding(pi)
    val theta               = position.rotationOnYAngleToFace(faceTarget) - partParentsRotation.y
    pi.withRotation(Vector3d.onY(theta))

  def withRotatedPartFacing(pi: PartInstance, facingPosition: Vector3d): DesignInstance =
    val rotatedTowardsTargetPI = rotatePartToFace(pi.partThatRotatesWhenFiring(rootPartInstance), facingPosition)
    this |+ rotatedTowardsTargetPI

  private lazy val hitBoxes = rootPartInstance.toHitBoxes

  def toHitBoxes(map: Map3D, diMap: DesignInstancesMap): List[HitBox[DiPi]] =
    replaceForContinuousRendering(map, diMap).zipWithIndex.flatMap: (di, idx) =>
      di.hitBoxes.map(h => h.withModel(DiPi(this, h.model, idx)))

  /** true if the part or any of its parents is destroyed
    */
  def isDestroyed(pi: PartInstance): Boolean                = trace(pi).exists(_.isDestroyedOnlyThisPart)
  def isDestroyed: Boolean                                  = rootPartInstance.isDestroyedOnlyThisPart
  def isAnyPartDamagedOrDestroyedAndNotMarkedToFix: Boolean = rootPartInstance.isAnyPartDamagedOrDestroyedAndNotMarkedToFixIncludingThis

  def isPotentialBuild: Boolean = !isFullyBuild || (hasDamagedPartsMarkedToFix && !isMoving)

  def worldPositionOfPart(
      partToFindPositionFor: PartInstance,
      lastSlots: List[String] = Nil
  ): Vector3d = rootPartInstance.position + relativePositionOfPartFromThisPart(partToFindPositionFor, lastSlots)

  /** does this have a PI that can load `o` and not filled up all requested spaces?
    */
  def shouldLoadOrdnance(o: OrdnanceDef): Boolean =
    val ndp = notDestroyedPartsIncludingThisIfNotDestroyed
    ndp.exists(_.canLoadAtLeast1Item(o)) && ndp.exists(_.canUseOrdnance(o))

  def isSamePlayer(otherDi: DesignInstance): Boolean = otherDi.player `=id=` player
  def isSamePlayer(p: Id[String, Player]): Boolean   = p `=id=` player

  def scaleOf(pi: PartInstance): Vector3d = trace(pi).map(_.partDef.scale).productVectors

  def clearAllSupplyingParts: DesignInstance =
    thisAndChildrenDeep.foldLeft(this): (di, pi) =>
      if pi.supplying.nonEmpty then di |+ pi.clearSupplying else di

  def connectedToOnMap(map: Map3D, diMap: DesignInstancesMap): List[DirectionCoordsXZ] =
    val nb = coords.toXZ.nearbyXZ
    nb.toDirectionCoords.filter: dc =>
      map.heightsAt(dc.coordsXZ).map(dc.coordsXZ.andY).flatMap(diMap.apply).exists(_.renderContinuousOnMap)

  def replaceForContinuousRendering(map: Map3D, diMap: DesignInstancesMap): List[DesignInstance] =
    if !rootPartInstance.isDestroyedOnlyThisPart && renderContinuousOnMap then
      val connectedTo = connectedToOnMap(map, diMap)
      if connectedTo.isEmpty then List(this)
      else
        connectedTo.map: dc =>
          val conCoords = dc.coordsXZ.andY(coords.y)
          val conPos    = conCoords.toWorldXYZ
          val dPos      = (conPos - position) / 4
          val dRot      = dc.direction.rotationVectorForFacing - rotation
          this |+ rootPartInstance.withPositionAndRotation(position + dPos, rotation + dRot)
    else List(this)

  /** true if the hex occupied by this DI is passable (because this DI is moving or is destroyed)
    */
  def isOccupiedHexByThisDIPassable: Boolean = !isStaticBuilding || isDestroyed || !rootPartInstance.isFullyBuildOnlyThisPart

  private def damagedParts: Seq[PartInstance]            = thisAndChildrenDeep.filter(_.isDamagedOnlyThisPart)
  private def damagedPartsMarkedToFix: Seq[PartInstance] = damagedParts.filter(_.orders.markToFix)
  def hasDamagedPartsMarkedToFix: Boolean                = damagedPartsMarkedToFix.nonEmpty

  def damageSummary: Double =
    val d =
      val cDam = rootPartInstance.childrenDeep.map(_.damage)
      if cDam.isEmpty then rootPartInstance.damage
      else rootPartInstance.damage * 0.5 + 0.5 * cDam.sum / cDam.size
    max(rootPartInstance.damage, d)

  def parts(slotTypes: Set[SlotType]): Seq[PartInstance] = notDestroyedPartsIncludingThisIfNotDestroyed.filter(pi => slotTypes(pi.partDef.slotType))

  /** sets pi.load.ordinances as per the ordinances used in the weapons of this DI
    */
  def requestOrdnanceAsPerWeapons: DesignInstance =
    val ro  = requireOrdnance
    val pis = thisAndChildrenDeep
      .filter(pi => pi.hasCarryCapability && pi.load.loadConfig.isEmpty)
      .map: pi =>
        ro.foldLeft(pi): (pi, o) =>
          pi.maxItemOrders(o, o.maxRequiredSupply)
    this |++ pis

  def suppliesState: SuppliesState =
    notDestroyedPartsIncludingThisIfNotDestroyed.map(_.suppliesState).foldLeft(SuppliesState.Full)(_ + _)

  def withActiveRoute(ar: Option[ActiveRoute]): DesignInstance = copy(route = ar)

  def toSummaryString: String =
    s"DesignInstance($id, $player, position= ${position.toSummaryString}, $facing - rotation: ${rotation.toSummaryString}, rootPartId=${rootPartInstance.id})"

  def toReportString: String =
    s"""
       |-----------------------------------------------------------------------------------
       |Name           : $name
       |Id             : $id
       |Player         : $player
       |Coords         : $coords
       |Position       : $position (coords position = ${if coords.toWorldXYZ == position then "Same" else coords.toWorldXYZ})
       |Facing         : $facing
       |Movements (from -> to) : ${movements.reverse.map(m => s"${m.to}").mkString("->")}
       |
       |Part Instances :
       |${rootPartInstance.toReportString(1)}
       |-----------------------------------------------------------------------------------
       |""".stripMargin

case class DiPi(di: DesignInstance, pi: PartInstance, idx: Int = 0) extends Id[String, DiPi]:
  override def id: String = s"dipi-${di.id}-${pi.id}-$idx"

case class DesignInstanceRef(id: Int) extends Id[Int, DesignInstance]

case class DiPiRef(di: DesignInstanceRef, pi: PartInstanceRef)
