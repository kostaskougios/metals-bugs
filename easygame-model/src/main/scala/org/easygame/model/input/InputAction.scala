package org.easygame.model.input

case class InputAction[A](action: A, pressed: Boolean, strength: Float, delta: Double) extends Action[A]
