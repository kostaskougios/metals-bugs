package world.model
import game.model.Id

trait Config[C <: Config[C]] extends Id[Int, C]:
  def id: Int
  def name: String
