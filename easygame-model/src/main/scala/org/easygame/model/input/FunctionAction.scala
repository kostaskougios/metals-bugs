package org.easygame.model.input

import org.easygame.view.ui.Handler

final case class FunctionAction(delta: Double, data: Any, handler: Handler) extends Action[String]:
  override def action = "function-action"
