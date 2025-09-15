package org.easygame.view

import org.easygame.model.ColorRGBA

sealed trait Paint extends MiProp

object Paint:
  def apply(
      color: ColorRGBA,
      materialNames: Set[String]
  ) = PaintMaterials(color, materialNames)

final case class PaintMaterials(
    color: ColorRGBA,
    materialNames: Set[String]
) extends Paint
    with MiProp:
  override def propTypeId = MiPropType.Paint

case class MultiPaint(paints: Map[String, ColorRGBA]) extends Paint with MiProp:
  override def propTypeId = MiPropType.Paint
