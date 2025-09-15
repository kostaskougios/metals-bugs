package org.easygame.model

import org.easygame.view.MiProp
import org.easygame.view.MiPropType

case class ThemeDef(resource: String) extends MiProp:
  override def propTypeId = MiPropType.ThemeDef
  val id: Int             = ResourceTempIdGenerator.nextId()
