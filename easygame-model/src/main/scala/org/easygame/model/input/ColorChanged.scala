package org.easygame.model.input

import org.easygame.model.ColorRGBA

final case class ColorChanged(name: String, color: ColorRGBA, delta: Double) extends Action[String]:
  override def action = "color_changed"
