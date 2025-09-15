package world.model.missions

import game.model.|+
import game.model.|-
import world.model.TroopsGame

final case class Missions(
    active: List[Mission],
    completed: List[Mission]
):
  def maxId: Int  = active.map(_.id).maxOption.orElse(completed.map(_.id).maxOption).getOrElse(0)
  def nextId: Int = maxId + 1

  def |+(m: Mission): Missions =
    val a = active |- m
    val c = completed |- m
    if m.isCompleted then copy(active = a, completed = m :: c)
    else copy(active = m :: a, completed = c)

  def complete(mission: Mission): Missions =
    if !active.exists(_ `=id=` mission) then throw IllegalArgumentException(s"Missions $this doesn't have mission $mission")
    copy(
      active |- mission,
      completed |+ mission
    )

  def visibleMissions(troopsGame: TroopsGame): List[Mission] =
    active ++ completed.takeWhile(m => troopsGame.time.time - m.completedAtTick < 60 * 1000 * 10)

object Missions:
  val Empty                               = Missions(Nil, Nil)
  def apply(missions: Mission*): Missions = Missions(missions.toList, Nil)
