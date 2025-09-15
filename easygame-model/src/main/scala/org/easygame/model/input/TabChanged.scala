package org.easygame.model.input

case class TabChanged(name: String, delta: Double, tab: Int) extends Action[String]:
  override def action = "tab-changed"
