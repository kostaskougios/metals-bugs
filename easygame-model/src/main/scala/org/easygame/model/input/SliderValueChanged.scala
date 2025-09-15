package org.easygame.model.input

final case class SliderValueChanged(name: String, delta: Double, value: Double) extends Action[String]:
  override def action = "value-changed"
