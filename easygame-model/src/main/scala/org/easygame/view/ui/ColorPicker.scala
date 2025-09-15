package org.easygame.view.ui

import game.collections.FastList.listOf
import org.easygame.model.ColorRGBA
import org.easygame.view.*

final case class ColorPicker(id: String, color: ColorRGBA = ColorRGBA.Black, disabled: Boolean = false, override val createIfNotInScene: Boolean = false)
    extends UiComponent:
  override val props                                          = listOf(ColorProp(color), DisabledProp(disabled))
  override def createProps                                    = Nil
  override def withChildren(children: Seq[ModelIdentifiable]) = this
