package org.easygame.model

import org.easygame.view.MiProp
import org.easygame.view.MiPropType

final case class TextureDef(
    resource: String
) extends MiProp:
  override def propTypeId = MiPropType.Texture
  val id: Int             = ResourceTempIdGenerator.nextId()
