package world.model

import game.model.*
import org.easygame.model.ColorRGBA
import world.PlayerSettings
import world.model.Types.Money
import world.model.design.Design
import world.model.design.PartDef
import world.model.missions.Mission
import world.model.missions.Missions
import world.model.notifications.Notification

final case class HumanPlayer(
    id: String,
    name: String,
    color1: ColorRGBA,
    color2: ColorRGBA,
    // available parts for the player as per their tech level
    availableParts: Seq[PartDef],
    availableItems: List[ItemLike[?]],
    loadConfigs: List[LoadConfig],
    manufactureConfigs: List[ManufactureConfig],
    routes: List[Route],
    designs: Seq[Design],
    allies: Set[PlayerRef],
    missions: Missions,
    notifications: List[Notification],
    money: Money,
    settings: PlayerSettings = PlayerSettings()
) extends Player:
  override def isHuman                                   = true
  override def |-(ref: Id[Int, Design])                  = copy(designs = designs |- ref)
  override def |+(design: Design): HumanPlayer           = copy(designs = designs |+ design)
  override def |++(ds: Iterable[Design]): HumanPlayer    = copy(designs = designs |++ ds)
  def |+(mission: Mission): HumanPlayer                  = copy(missions = missions |+ mission)
  def |+(notification: Notification): HumanPlayer        = copy(notifications = notifications |+ notification)
  override def |+(loadConfig: LoadConfig): Player        = copy(loadConfigs = loadConfigs |+ loadConfig)
  override def |-(loadConfig: LoadConfig): Player        = copy(loadConfigs = loadConfigs |- loadConfig)
  override def |+(manufactureConfig: ManufactureConfig)  = copy(manufactureConfigs = manufactureConfigs |+ manufactureConfig)
  override def |-(manufactureConfig: ManufactureConfig)  = copy(manufactureConfigs = manufactureConfigs |- manufactureConfig)
  def |++(notifications: Seq[Notification]): HumanPlayer = copy(notifications = this.notifications |++ notifications)

  def |+(route: Route): HumanPlayer             = copy(routes = routes |+ route)
  def |-(route: Route): HumanPlayer             = copy(routes = routes |- route)
  def refOpt(routeRef: RouteRef): Option[Route] = routes.findByRef(routeRef)

  def withSettings(settings: PlayerSettings): HumanPlayer = copy(settings = settings)
  def clearNotifications: HumanPlayer                     = copy(notifications = Nil)
  def maxNotificationId: Int                              = notifications.map(_.id).maxOption.getOrElse(0)

  override def withDesigns(designs: Seq[Design]) = copy(designs = designs)

  def complete(mission: Mission): HumanPlayer =
    copy(
      missions = missions.complete(mission)
    )
  override def addMoney(m: Money): Player     = copy(money = money + m)

  def routesSorted: List[Route] = routes.sortBy(_.name.toUpperCase)
