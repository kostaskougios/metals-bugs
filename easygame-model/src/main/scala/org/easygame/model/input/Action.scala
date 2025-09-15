package org.easygame.model.input

trait Action[A]:
  def action: A
  def delta: Double
