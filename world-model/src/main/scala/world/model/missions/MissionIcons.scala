package world.model.missions

import org.easygame.model.TextureDef

object MissionIcons:
  val MissionInProgress = TextureDef("res://assets/images/mission-in-progress.png")
  val MissionCompleted  = TextureDef("res://assets/images/mission-completed.png")

  val All = Seq(MissionCompleted, MissionInProgress)
