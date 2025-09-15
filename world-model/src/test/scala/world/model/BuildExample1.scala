package world.model
import scala.language.implicitConversions

import world.model.CommonExamples.Player1
import world.model.CommonExamples.Player1Ref
import world.model.WorldBuilders.*
import world.model.capabilities.CarryCapability

object BuildExample1:
  val Chassis1Requiring1UnitOfWork    = part(partDef = partDef(cost = buildCost(work = 1, resources = resourceCostList(1, 2, 3, 4))))
  val Tank1DesignRequiring1UnitOfWork = design(rootPart = Some(Chassis1Requiring1UnitOfWork))
  val Chassis2Requiring4UnitOfWork    = part(partDef = partDef(cost = buildCost(work = 4, resources = resourceCostList(1, 2, 3, 4))))
  val Tank2DesignRequiring4UnitOfWork = design(rootPart = Some(Chassis2Requiring4UnitOfWork))

  val EngineeringCapability2UnitsOfWorkPerTurn = engineeringCapability(workPerTurn = 2, rangeInHexes = 4)
  val Engineer1With2UnitsOfWorkPerTurnNoLoad   = designInstance(
    id = 100,
    player = Player1Ref,
    rootPartInstance = partInstance(partDef =
      partDef(
        engineeringCapability = EngineeringCapability2UnitsOfWorkPerTurn,
        carryCapability = CarryCapability.SupplyDepotCarry
      )
    )
  )
  val Engineer1With2UnitsOfWorkPerTurn         =
    Engineer1With2UnitsOfWorkPerTurnNoLoad
      .loadItemIgnoreRemaining(ResourceDef.Wood, 10)
      .loadItemIgnoreRemaining(ResourceDef.Iron, 10)
      .loadItemIgnoreRemaining(ResourceDef.Stone, 10)
      .loadItemIgnoreRemaining(ResourceDef.Coal, 10)

  val Engineer2With2UnitsOfWorkPerTurn =
    designInstance(
      id = 101,
      player = Player1Ref,
      rootPartInstance =
        partInstance(partDef = partDef(engineeringCapability = EngineeringCapability2UnitsOfWorkPerTurn, carryCapability = CarryCapability.SupplyDepotCarry))
    ).loadItemIgnoreRemaining(ResourceDef.Wood, 10)
      .loadItemIgnoreRemaining(ResourceDef.Iron, 10)
      .loadItemIgnoreRemaining(ResourceDef.Stone, 10)
      .loadItemIgnoreRemaining(ResourceDef.Coal, 10)

  val ToBuildTank1Design1UnitOfWork =
    designInstance(
      id = 200,
      rootPartInstance = PartInstance(Player1, Tank1DesignRequiring1UnitOfWork.rootPart.get),
      player = Player1Ref
    )

  val ToBuildTank2Design4UnitOfWork =
    designInstance(
      id = 201,
      rootPartInstance = PartInstance(Player1, Tank2DesignRequiring4UnitOfWork.rootPart.get),
      player = Player1Ref
    )
