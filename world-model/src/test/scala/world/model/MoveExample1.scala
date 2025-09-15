package world.model

import world.model.WorldBuilders.*
import world.model.capabilities.MoveCapability

object MoveExample1:
  val ChassisMoves10Offroad10OnRoad             = part(partDef = partDef(moveCapability = MoveCapability(10, 10)))
  val TankDesignMoves10Offroad10OnRoad          = design(rootPart = Some(ChassisMoves10Offroad10OnRoad))
  val TankDesignInstance1Moves10Offroad10OnRoad =
    designInstance(1, rootPartInstance = PartInstance(humanPlayer(), TankDesignMoves10Offroad10OnRoad.rootPart.get)).fullyBuild
  val TankDesignInstance2Moves10Offroad10OnRoad =
    designInstance(2, rootPartInstance = PartInstance(humanPlayer(), TankDesignMoves10Offroad10OnRoad.rootPart.get)).fullyBuild
