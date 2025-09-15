package world.model.notifications

import game.model.Id

// id is unique per player
case class Notification(id: Int, title: String, description: String, sound: Option[String] = None) extends Id[Int, Notification]

object Notification:
  val AttackNotificationSound = Some("res://assets/music/under-attack.mp3")
