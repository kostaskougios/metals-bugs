package org.easygame.view.ui

import org.easygame.view.MiProp
import org.easygame.view.MiPropType

enum FocusMode extends MiProp:
  override def propTypeId = MiPropType.FocusMode
  case None
  case Click
  case All
