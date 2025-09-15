package org.easygame.model

case class Material(
    color: ColorRGBA
)

object Material:
  val UnshadedWhite            = Material(ColorRGBA.White)
  val UnshadedWhiteTransparent = Material(ColorRGBA.WhiteTransparent)
  val UnshadedYellow           = Material(ColorRGBA.Yellow)
  val UnshadedGreen            = Material(ColorRGBA.Green)
  val UnshadedBrown            = Material(ColorRGBA.Brown)
  val UnshadedBlue             = Material(ColorRGBA.Blue)
