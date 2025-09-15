package org.easygame.model.input

final case class TextChanged(name: String, text: String, delta: Double) extends Action[String]:
  override def action = "on_text_changed"
