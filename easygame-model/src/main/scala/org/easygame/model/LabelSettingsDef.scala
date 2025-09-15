package org.easygame.model

import org.easygame.view.MiProp
import org.easygame.view.MiPropType

case class LabelSettingsDef(resource: String) extends MiProp:
  override def propTypeId = MiPropType.LabelSettingsDef
  val id: Int             = ResourceTempIdGenerator.nextId()
