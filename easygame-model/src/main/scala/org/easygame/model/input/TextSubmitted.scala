package org.easygame.model.input

case class TextSubmitted(name: String, text: String, delta: Double) extends Action[String]:
  override def action = "on_text_submitted"
