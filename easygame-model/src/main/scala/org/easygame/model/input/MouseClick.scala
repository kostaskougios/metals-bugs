package org.easygame.model.input

import org.easygame.model.Ray
import org.easygame.model.Vector2d

case class MouseClick(button: MouseButton, pressed: Boolean, delta: Double, x: Double, y: Double, ray: Ray, hoveredControl: Option[String])
    extends Action[String]:
  override def action = "mouse-click"

  def vector: Vector2d = Vector2d(x, y)

  def isOverRootControl: Boolean = hoveredControl.contains("root")
  def isLeftClick: Boolean       = button == MouseButton.Left
  def isMouseWheel: Boolean      = button == MouseButton.WheelUp || button == MouseButton.WheelDown
