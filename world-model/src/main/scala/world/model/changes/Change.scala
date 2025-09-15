package world.model.changes
import world.PlayerSettings
import world.model.PlayerRef
import world.model.missions.Mission

sealed trait Change
case class MissionChange(player: PlayerRef, mission: Mission)                extends Change
case class PlayerSettingsChange(player: PlayerRef, settings: PlayerSettings) extends Change
