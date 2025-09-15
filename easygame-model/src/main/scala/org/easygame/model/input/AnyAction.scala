package org.easygame.model.input

trait AnyAction

trait AnyDefinedAction extends AnyAction:
  def action: String
