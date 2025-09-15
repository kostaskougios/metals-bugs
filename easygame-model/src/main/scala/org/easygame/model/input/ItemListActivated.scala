package org.easygame.model.input

case class ItemListActivated(name: String, activatedIndex: Int, delta: Double) extends Action[String]:
  override def action = "on_item_activated"
