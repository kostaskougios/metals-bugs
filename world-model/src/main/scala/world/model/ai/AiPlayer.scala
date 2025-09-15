package world.model.ai

import game.model.Id
import game.model.|+
import game.model.|++
import game.model.|-
import org.easygame.model.ColorRGBA
import world.model.*
import world.model.Types.Money
import world.model.design.Design
import world.model.design.PartDef
final case class AiPlayer(
    id: String,
    name: String,
    color1: ColorRGBA,
    color2: ColorRGBA,
    // available parts for the player as per their tech level
    availableParts: Seq[PartDef],
    availableItems: Seq[ItemLike[?]],
    designs: Seq[Design],
    strategy: AiStrategy,
    allies: Set[PlayerRef],
    money: Money
) extends Player:
  override def isHuman                             = false
  override def |-(ref: Id[Int, Design])            = copy(designs = designs |- ref)
  override def |+(design: Design): AiPlayer        = copy(designs = designs |+ design)
  override def |++(ds: Iterable[Design]): AiPlayer = copy(designs = designs |++ ds)
  override def withDesigns(designs: Seq[Design])   = copy(designs = designs)
  override def loadConfigs                         = Nil
  override def manufactureConfigs                  = Nil
  override def routes                              = Nil

  def addAllies(ps: Seq[PlayerRef]): AiPlayer = copy(allies = allies ++ ps)

  def runAi(troopsGame: TroopsGame): TroopsGame = strategy.runAi(troopsGame)

  override def |+(loadConfig: LoadConfig): Player       = ???
  override def |-(loadConfig: LoadConfig): Player       = ???
  override def |+(manufactureConfig: ManufactureConfig) = ???
  override def |-(manufactureConfig: ManufactureConfig) = ???

  override def addMoney(m: Money): Player = copy(money = money + m)
