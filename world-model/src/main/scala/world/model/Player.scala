package world.model

import game.model.Id
import game.model.findByRef
import game.model.getByRef
import org.easygame.model.ColorRGBA
import world.model.Types.Money
import world.model.design.Design
import world.model.design.DesignRef
import world.model.design.PartDef
import world.model.design.SlotType

trait Player extends Id[String, Player]:
  def id: String
  def name: String
  def color1: ColorRGBA
  def color2: ColorRGBA
  // available parts for the player as per their tech level
  def availableParts: Seq[PartDef]
  def availableItems: Seq[ItemLike[?]]
  def designs: Seq[Design]
  def withDesigns(designs: Seq[Design]): Player
  def |-(ref: Id[Int, Design]): Player
  def |+(design: Design): Player
  def |++(designs: Iterable[Design]): Player
  def |+(loadConfig: LoadConfig): Player
  def |-(loadConfig: LoadConfig): Player
  def |+(manufactureConfig: ManufactureConfig): Player
  def |-(manufactureConfig: ManufactureConfig): Player
  def allies: Set[PlayerRef]
  def isHuman: Boolean
  def loadConfigs: List[LoadConfig]
  def maxLoadConfigId: Int        = loadConfigs.map(_.id).maxOption.getOrElse(0)
  def maxManufactureConfigId: Int = manufactureConfigs.map(_.id).maxOption.getOrElse(0)
  def manufactureConfigs: List[ManufactureConfig]

  def routes: List[Route]
  def maxRouteId: Int = routes.map(_.id).maxOption.getOrElse(0)

  def ref(r: LoadConfigRef): LoadConfig                          = loadConfigs.getByRef(r)
  def refOpt(r: LoadConfigRef): Option[LoadConfig]               = loadConfigs.findByRef(r)
  def ref(r: ManufactureConfigRef): ManufactureConfig            = manufactureConfigs.getByRef(r)
  def refOpt(r: ManufactureConfigRef): Option[ManufactureConfig] = manufactureConfigs.findByRef(r)
  def ref(r: RouteRef): Route                                    = routes.getByRef(r)

  def toRef: PlayerRef                                       = PlayerRef(id)
  def maxDesignId: Int                                       = if designs.isEmpty then 0 else designs.map(_.id).max
  def availablePartsFor(types: List[SlotType]): Seq[PartDef] = availableParts.filter(p => types.contains(p.slotType))
  def designOf(designId: Int): Option[Design]                = designs.find(_.id == designId)
  def refOpt(r: DesignRef)                                   = designs.findByRef(r)
  def ref(r: DesignRef)                                      = designs.getByRef(r)
  def isEnemyOf(other: PlayerRef): Boolean                   = id != other.id && !allies(other)
  def isFriendly(other: PlayerRef): Boolean                  = id == other.id || allies(other)
  def human: HumanPlayer                                     = asInstanceOf[HumanPlayer]
  def money: Money
  def addMoney(m: Money): Player

  def canSpend(m: Money): Boolean = money >= m
  def spend(m: Money)             =
    if money - m < 0 then throw IllegalArgumentException(s"Can't spend $m out of $money")
    addMoney(-m)

extension (players: Seq[Player])
  def findId(id: String): Option[Player] = players.find(_.id == id)
  def getId(id: String): Player          = findId(id).get

case class PlayerRef(id: String) extends Id[String, Player]:
  def isHuman(tg: TroopsGame): Boolean = tg.refOpt(this).exists(_.isHuman)

type PlayerIdRef = Id[String, Player]
