package world.model

import scala.annotation.targetName

case class Battleground(maxId: Int, firedOrdinances: List[FiredOrdnance], explosions: List[Explosion]):
  def size: Int = firedOrdinances.size

  @targetName("createExplosion")
  def create(f: Int => Explosion): Battleground =
    val e = f(maxId)
    Battleground(maxId + 1, firedOrdinances, e :: explosions)

  @targetName("createFiredOrdnance")
  def create(f: Int => FiredOrdnance): Battleground =
    val fo = f(maxId)
    Battleground(maxId + 1, fo :: firedOrdinances, explosions)

  def withFiredOrdinances(fos: List[FiredOrdnance]): Battleground = copy(firedOrdinances = fos)
  def withExplosions(exps: List[Explosion]): Battleground         = copy(explosions = exps)
  def resetTime: Battleground                                     = Battleground(maxId, firedOrdinances.map(_.resetTime), explosions)

object Battleground:
  val Empty = Battleground(0, Nil, Nil)
