package org.easygame.model.input

case class ItemListSelected(name: String, selectedIndex: Int, delta: Double) extends Action[String]:
  override def action = "on_item_selected"
