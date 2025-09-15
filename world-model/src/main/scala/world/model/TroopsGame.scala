package world.model

import scala.annotation.targetName

import game.model.Id
import game.model.|+
import game.model.|++
import monocle.syntax.all.*
import org.easygame.model.HitBox
import org.easygame.model.Vector3d
import world.model.ai.AiPlayer
import world.model.design.Design
import world.model.design.DesignRef
import world.model.design.Part
import world.model.design.PartRef
import world.model.notifications.Notification

final case class TroopsGame(
    id: String,
    time: ReplayTime,
    map: Map3D,
    diMap: DesignInstancesMap,
    players: Seq[Player],
    battleground: Battleground = Battleground.Empty,
    gameSpeed: GameSpeed = GameSpeed.Normal
) extends Id[String, TroopsGame]:
  def withFrameUpdate(t: ReplayTime, disUpdated: Seq[DesignInstance], disUnchanged: Seq[Int], battleground: Battleground): TroopsGame =
    copy(
      time = t,
      diMap = DesignInstancesMap(disUnchanged.flatMap(diMap.get) ++ disUpdated),
      battleground = battleground
    )

  def withFullFrame(t: ReplayTime, diMap: DesignInstancesMap, battleground: Battleground): TroopsGame =
    copy(time = t, diMap = diMap, battleground = battleground)
  def withDiMap(diMap: DesignInstancesMap): TroopsGame                                                = copy(diMap = diMap)
  def withMap(map: Map3D): TroopsGame                                                                 = copy(map = map)
  def withTime(t: ReplayTime): TroopsGame                                                             = copy(time = t)
  def withGameSpeed(gs: GameSpeed): TroopsGame                                                        = copy(gameSpeed = gs)
  def withPlayers(players: Seq[Player]): TroopsGame                                                   = copy(players = players)

  def advanceToNextFrame: TroopsGame = copy(time = time + 1)

  /** insert or update
    */
  def |+[ID, A <: Id[ID, A]](a: A)(using op: TGOp[ID, A]): TroopsGame       = op.addOrUpdate(this, a)
  def |++[ID, A <: Id[ID, A]](l: Seq[A])(using op: TGOp[ID, A]): TroopsGame =
    l.foldLeft(this): (tg, a) =>
      tg |+ a

  def |+(n: Notification): TroopsGame =
    val ps = humanPlayers.map(_ |+ n)
    this.focus(_.players).modify(_ |++ ps)

  def refOpt[ID, A <: Id[ID, A]](r: Id[ID, A])(using op: TGOp[ID, A]): Option[A] = op.find(this, r.id)
  def ref[ID, A <: Id[ID, A]](r: Id[ID, A])(using op: TGOp[ID, A]): A            = op.findGet(this, r.id)

  def ref(diRef: Id[Int, DesignInstance], piRef: Id[Int, PartInstance]): PartInstance   = ref(diRef).ref(piRef)
  def ref(playerRef: PlayerRef, dRef: DesignRef, pRef: PartRef): (Player, Design, Part) =
    val player = ref(playerRef)
    val d      = player.ref(dRef)
    val p      = d.ref(pRef)
    (player, d, p)

  @targetName("createExplosion")
  def create(f: Int => Explosion): TroopsGame =
    this.focus(_.battleground).modify(_.create(f))

  @targetName("createFiredOrdnance")
  def create(f: Int => FiredOrdnance): TroopsGame =
    this.focus(_.battleground).modify(_.create(f))

  def withFiredOrdinances(fos: List[FiredOrdnance]): TroopsGame =
    copy(battleground = battleground.withFiredOrdinances(fos))

  def withExplosions(exps: List[Explosion]): TroopsGame =
    copy(battleground = battleground.withExplosions(exps))

  def resetForReplay: TroopsGame = copy(battleground = battleground.resetTime)

  def clearAllPlayerNotifications = this |++ humanPlayers.map(_.clearNotifications)

  def designInstancesHitBoxes: Iterable[HitBox[DiPi]] = diMap.designInstancesIterable.filterNot(_.isDestroyed).flatMap(_.toHitBoxes(map, diMap))

  def hexHitBoxesIfInside(at: Vector3d): List[HitBox[Id[?, ?]]] =
    val coords = at.toCoords.upY
    val h      = map(coords)
    if h.isUndefined then Nil
    else h.toHitBoxes.filter(_.isInside(at))

  def humanPlayers: Seq[HumanPlayer] = players.collect:
    case hp: HumanPlayer => hp
  def aiPlayers: Seq[AiPlayer]       = players.collect:
    case aip: AiPlayer => aip

  def humanPlayerTroopsAt(coords: Coords): List[DesignInstance] =
    diMap(coords).filter(di => refOpt(di.player).exists(_.isHuman))

  def toSummaryString: String = diMap.toSummaryString

object TroopsGame:
  val Empty = TroopsGame("", ReplayTime(0), Map3D.empty(1, 1), DesignInstancesMap.Empty, Nil)

given TGPlayerOp()
given TGDesignInstanceOp()

trait TGOp[ID, A <: Id[ID, A]]:
  def addOrUpdate(tg: TroopsGame, a: A): TroopsGame
  def find(tg: TroopsGame, id: ID): Option[A]
  def findGet(tg: TroopsGame, id: ID): A

class TGPlayerOp extends TGOp[String, Player]:
  override def addOrUpdate(tg: TroopsGame, p: Player) =
    tg.focus(_.players).modify(_ |+ p)

  override def find(tg: TroopsGame, id: String)    = tg.players.findId(id)
  override def findGet(tg: TroopsGame, id: String) = tg.players.getId(id)

class TGDesignInstanceOp extends TGOp[Int, DesignInstance]:
  override def addOrUpdate(tg: TroopsGame, di: DesignInstance) =
    tg.focus(_.diMap)
      .modify(_ |+ di)
  override def find(tg: TroopsGame, id: Int)                   = tg.diMap.get(id)
  override def findGet(tg: TroopsGame, id: Int)                = tg.diMap(id)
