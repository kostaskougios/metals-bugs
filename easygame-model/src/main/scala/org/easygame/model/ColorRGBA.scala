package org.easygame.model

case class ColorRGBA(r: Double, g: Double, b: Double, a: Double):
  def *(c: ColorRGBA): ColorRGBA      = ColorRGBA(r * c.r, g * c.g, b * c.b, a * c.a)
  def *(f: Double): ColorRGBA         = ColorRGBA(r * f, g * f, b * f, a)
  def withAlpha(a: Double): ColorRGBA = copy(a = a)

object ColorRGBA:
  val Black            = ColorRGBA(0, 0, 0, 1)
  val White            = ColorRGBA(1, 1, 1, 1)
  val WhiteTransparent = ColorRGBA(1, 1, 1, 0.5)
  val Yellow           = ColorRGBA(1, 1, 0, 1)
  val Blue             = ColorRGBA(0, 0, 1, 1)
  val Red              = ColorRGBA(1, 0, 0, 1)
  val Green            = ColorRGBA(0, 1, 0, 1)
  val Chaki            = ColorRGBA(0.3662331, 0.43361, 0.3760641, 1)
  val Brown            = ColorRGBA(0.75, 0.6, 0.4, 1)

  val Military   = ColorRGBA(0.3, 0.5, 0.2, 1)
  val Desert     = ColorRGBA(0.8, 0.7, 0.5, 1)
  val Soviet     = ColorRGBA(0.7, 0.1, 0.1, 1)
  val Industrial = ColorRGBA(0.5, 0.5, 0.5, 1)
  val Stealth    = ColorRGBA(0.2, 0.2, 0.2, 1)
  val Flame      = ColorRGBA(0.9, 0.4, 0.1, 1)
