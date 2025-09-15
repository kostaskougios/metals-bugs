package troops.serverclient.model

import world.model.*
import world.model.changes.Change
import world.model.design.Design
import world.model.design.DesignRef
import world.model.design.PartRef

sealed trait ClientRequest
// ------------------------------------------------------------------------
// Game creation
// ------------------------------------------------------------------------
case class CreateGame(details: GameDetails) extends ClientRequest
case class JoinGame(id: String)             extends ClientRequest

case class CloseSession() extends ClientRequest

// ------------------------------------------------------------------------
// In game
// ------------------------------------------------------------------------

case class UpdateAttackOrders(gameId: String, di: DesignInstanceRef, pi: PartInstanceRef, order: AttackOrder)    extends ClientRequest
case class UpdateAttackPartOrders(gameId: String, di: DesignInstanceRef, pi: PartInstanceRef, order: AttackPart) extends ClientRequest
case class UpdateMovement(gameId: String, di: DesignInstanceRef, movements: List[Movement])                      extends ClientRequest

case class ModifyMaxItems(
    gameId: String,
    playerRef: PlayerRef,
    diRefOpt: Option[DesignInstanceRef],
    piRefOpt: Option[PartInstanceRef],
    dRefOpt: Option[DesignRef],
    pRefOpt: Option[PartRef],
    configType: ItemConfigType,
    item: ItemLike[?],
    value: Int
) extends ClientRequest

case class ChangeItemConfig(
    gameId: String,
    playerRef: PlayerRef,
    diRefOpt: Option[DesignInstanceRef],
    piRefOpt: Option[PartInstanceRef],
    dRefOpt: Option[DesignRef],
    pRefOpt: Option[PartRef],
    configType: ItemConfigType,
    configId: Int
) extends ClientRequest

case class ChangeItemConfigName(
    gameId: String,
    playerRef: PlayerRef,
    diRefOpt: Option[DesignInstanceRef],
    piRefOpt: Option[PartInstanceRef],
    dRefOpt: Option[DesignRef],
    pRefOpt: Option[PartRef],
    itemConfigType: ItemConfigType,
    name: String
) extends ClientRequest

case class CreateItemConfig(
    gameId: String,
    playerRef: PlayerRef,
    diRefOpt: Option[DesignInstanceRef],
    piRefOpt: Option[PartInstanceRef],
    dRefOpt: Option[DesignRef],
    pRefOpt: Option[PartRef],
    itemConfigType: ItemConfigType
) extends ClientRequest
case class DeleteItemConfig(gameId: String, playerRef: PlayerRef, configId: Int, itemConfigType: ItemConfigType) extends ClientRequest

case class MarkToFix(gameId: String, di: DesignInstanceRef, pi: PartInstanceRef, isMarked: Boolean)           extends ClientRequest
case class UpdateLogisticsPriority(gameId: String, di: DesignInstanceRef, pi: PartInstanceRef, priority: Int) extends ClientRequest
case class UpdateItemToLoad(
    gameId: String,
    playerRef: PlayerRef,
    diRefOpt: Option[DesignInstanceRef],
    piRefOpt: Option[PartInstanceRef],
    dRefOpt: Option[DesignRef],
    pRefOpt: Option[PartRef],
    configType: ItemConfigType,
    item: ItemLike[?],
    onOff: Boolean
) extends ClientRequest

case class CreateOrUpdateDesign(gameId: String, player: PlayerRef, design: Design)                extends ClientRequest
case class DeleteDesign(gameId: String, playerRef: PlayerRef, designRef: DesignRef)               extends ClientRequest
case class StartBuild(gameId: String, playerRef: PlayerRef, coords: Coords, designRef: DesignRef) extends ClientRequest
case class DemolishBuild(gameId: String, playerRef: PlayerRef, coords: Coords)                    extends ClientRequest

case class ApplyChange(gameId: String, change: List[Change]) extends ClientRequest
case class ChangeGameSpeed(gameId: String, speed: GameSpeed) extends ClientRequest

case class NewRoute(gameId: String, playerRef: PlayerRef)                                                          extends ClientRequest
case class RemoveRoute(gameId: String, playerRef: PlayerRef, routeRef: RouteRef)                                   extends ClientRequest
case class RenameRoute(gameId: String, playerRef: PlayerRef, routeRef: RouteRef, name: String)                     extends ClientRequest
case class AddRouteWaypoint(gameId: String, playerRef: PlayerRef, routeRef: RouteRef, coordsXZ: CoordsXZ, at: Int) extends ClientRequest
case class RemoveRouteWaypoint(gameId: String, playerRef: PlayerRef, routeRef: RouteRef, idx: Int)                 extends ClientRequest
