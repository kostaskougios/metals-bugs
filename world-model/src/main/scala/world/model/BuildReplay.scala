package world.model
import org.easygame.maths.MathExt.max
import world.model.Replay.Dt
import world.model.capabilities.EngineeringCapability
import world.model.given
import world.util.CoordsXZCache

class BuildReplay(coordsXZCache: CoordsXZCache):
  def calcCaps(troopsGame: TroopsGame, replayCache: ReplayCache): List[BuildCap] =
    for
      di <- replayCache.fullyBuild(troopsGame).filter(di => !di.isMoving)
      pi <- di.notDestroyedPartsIncludingThisIfNotDestroyed
      c = pi.activeEngineeringCapability if c.nonEmpty
    yield
      val nearByXZ = coordsXZCache.nearbyXZ(di.coords.toXZ, c.range, troopsGame.map).toSeq
      BuildCap(di.coords, di.toRef, pi.toRef, c, nearByXZ)

  def calcFrame(troopsGame: TroopsGame, replayCache: ReplayCache): TroopsGame =
    val caps              = calcCaps(troopsGame, replayCache)
    val updatedTroopsGame = caps
      .foldLeft(troopsGame):
        case (troopsGame, cap) =>
          val workForStep     = cap.cap.workPerTurn * Dt
          val builderRef      = cap.builderRef
          val buildingPartRef = cap.buildingPartRef
          try
            val builder                       = troopsGame.ref(builderRef)
            val buildingPart                  = builder.ref(buildingPartRef)
            val pbCoords                      = buildingPart.orders.building.map(_.buildCoords) ++ replayCache
              .designInstancesIn(troopsGame, cap.nearByXZ)
              .filter(_.isPotentialBuild)
              .map(_.coords)
            val diMap                         = troopsGame.diMap
            val (updatedTroopsGame, workLeft) = pbCoords
              .foldLeft((troopsGame, workForStep)):
                case ((troopsGame, workRemaining), potentialBuildCoords) =>
                  progressBuild(troopsGame, workRemaining, potentialBuildCoords, builderRef, buildingPartRef)
            val tg                            = if workLeft == workForStep && buildingPart.orders.building.nonEmpty then
              val bDi  = diMap(builderRef)
              val bPi  = bDi.ref(buildingPartRef)
              val uBPi = bPi.withBuilding(None)
              updatedTroopsGame |+ (bDi |+ uBPi)
            else updatedTroopsGame
            tg
          catch
            case t: Throwable =>
              throw RuntimeException(s"Error while building with $builderRef and building part $buildingPartRef", t)
    updatedTroopsGame

  private def progressBuild(
      troopsGame: TroopsGame,
      workRemaining: Double,
      potentialBuildCoords: Coords,
      builderRef: DesignInstanceRef,
      buildingPartRef: PartInstanceRef
  ): (TroopsGame, Double) =
    if workRemaining <= 0 then (troopsGame, 0.0)
    else
      val diMap      = troopsGame.diMap
      val builder    = troopsGame.ref(builderRef)
      val buildDis   = diMap(potentialBuildCoords).filter(di => di `!=id` builderRef && di.isSamePlayer(builder.player))
      val buildPiDis =
        buildDis.flatMap: buildDi =>
          buildDi.thisAndChildrenDeep
            .filter(pi => !pi.isFullyBuildOnlyThisPart || (pi.isDamagedOnlyThisPart && pi.orders.markToFix))
            .map: buildPi =>
              DiPiRef(buildDi.toRef, buildPi.toRef)

      buildPiDis.foldLeft((troopsGame, workRemaining)):
        case ((troopsGame, workRemaining), buildPiDi) =>
          val builderUpd      = troopsGame.ref(builderRef)
          val buildingPartUpd = builderUpd.ref(buildingPartRef)
          val buildDi         = troopsGame.ref(buildPiDi.di)
          val buildPi         = buildDi.ref(buildPiDi.pi)
          progressBuildOnPi(troopsGame, workRemaining, buildDi, buildPi, builderUpd, buildingPartUpd, potentialBuildCoords)

  private def progressBuildOnPi(
      troopsGame: TroopsGame,
      workRemaining: Double,
      buildDiInit: DesignInstance,
      buildPiInit: PartInstance,
      builderInit: DesignInstance,
      buildingPart: PartInstance,
      potentialBuildCoords: Coords
  ): (TroopsGame, Double) =
    if workRemaining <= 0 then (troopsGame, 0.0)
    else
      val (buildDi, buildPi) = if buildPiInit.isDamagedOnlyThisPart then
        val di = buildDiInit.convertDestroyedToBuilding(buildPiInit)
        (di, di.ref(buildPiInit))
      else (buildDiInit, buildPiInit)
      val underConstruction  = buildPi.progressBuild(workRemaining)
      // calc used resources
      val dWork              = underConstruction.workDone - buildPi.workDone
      val cost               = buildPi.cost.work
      def ru(r: Double)      = dWork * r / cost
      val buildCostRes       = buildPi.cost.resources.map(rc => rc.copy(cost = ru(rc.cost)))
      val player             = troopsGame.ref(builderInit.player)
      val moneyCost          = ru(buildPi.cost.money)

      if builderInit.canSpend(buildCostRes) && player.canSpend(moneyCost) then
        // update DI
        val remainingWork          = max(0, workRemaining - underConstruction.remainingWork)
        val b                      = Building(buildingPart.toRef, potentialBuildCoords)
        val constructionPos        = potentialBuildCoords.toWorldXYZ
        val uBuildDi               = buildDi |+ underConstruction
        // make sure the builder can potentially build itself
        val builderAndBuildAreSame = builderInit `=id=` uBuildDi
        val builder                = if builderAndBuildAreSame then uBuildDi else builderInit
        val rotatedBuildingPart    = builder.rotatePartToFace(buildingPart, constructionPos).withBuilding(Some(b))
        val updatedBuilder         = (builder |+ rotatedBuildingPart).spend(buildCostRes)
        val updatedPlayer          = player.spend(moneyCost)

        val tg = (if builderAndBuildAreSame then troopsGame |+ updatedBuilder else troopsGame |+ updatedBuilder |+ uBuildDi) |+ updatedPlayer
        (tg, remainingWork)
      else
        // no resources left
        (troopsGame |+ (builderInit |+ buildingPart.withBuilding(None)), 0.0)

case class BuildCap(
    builderCoords: Coords,
    builderRef: DesignInstanceRef,
    buildingPartRef: PartInstanceRef,
    cap: EngineeringCapability,
    nearByXZ: Seq[CoordsXZ]
)
