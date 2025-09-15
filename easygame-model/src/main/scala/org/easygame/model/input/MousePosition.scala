package org.easygame.model.input

import org.easygame.model.Ray
import org.easygame.model.Vector2d

case class MousePosition(x: Double, y: Double, dx: Double, dy: Double, ray: Ray, hoveredControl: Option[String]) extends Action[String]:
  override def action: String = "mouse-position"

  def isOverRootControl: Boolean = hoveredControl.contains("root")
  def toVector2f: Vector2d       = Vector2d(x, y)
  override def delta             = 0f

object MousePosition:
  val Zero = MousePosition(0, 0, 0, 0, Ray.Empty, None)
