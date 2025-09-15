package org.easygame.model.feedback

import game.model.Id
import org.easygame.model.Vector2d

trait ReturnProperty extends Id[String, ReturnProperty]

enum ReturnProperties:
  case UnprojectPosition

case class UnprojectPosition(id: String, position: Option[Vector2d]) extends ReturnProperty
