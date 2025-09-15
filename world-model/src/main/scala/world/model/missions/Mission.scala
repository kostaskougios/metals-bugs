package world.model.missions

import scala.annotation.unused

import game.model.Id
import world.model.HumanPlayer
import world.model.TroopsGame
import world.model.changes.Change

trait Mission extends Id[Int, Mission]:
  def id: Int // Unique per player
  def title(troopsGame: TroopsGame): String
  def description(troopsGame: TroopsGame): String
  def isCompleted: Boolean
  def completedAtTick: Long

  /** called on the client to check the state of a mission
    */
  def checkStatePerFrameOnClient(troopsGame: TroopsGame, tick: Long): List[Change] = Nil

  /** called on the server to update the state of a mission
    */
  def updateStatePerTurnOnServer(@unused player: HumanPlayer, troopsGame: TroopsGame): TroopsGame = troopsGame
