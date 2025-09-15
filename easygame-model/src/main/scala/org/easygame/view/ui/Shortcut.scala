package org.easygame.view.ui

import org.easygame.view.MiProp
import org.easygame.view.MiPropType

case class Shortcut(keyEvent: Option[InputEventKey]) extends MiProp:
  override def propTypeId = MiPropType.Shortcut
