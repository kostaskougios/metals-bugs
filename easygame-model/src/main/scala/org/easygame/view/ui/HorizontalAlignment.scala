package org.easygame.view.ui

import org.easygame.view.MiProp
import org.easygame.view.MiPropType

enum HorizontalAlignment extends MiProp:
  override def propTypeId = MiPropType.HorizontalAlignment
  case Center
  case Fill
  case Left
  case Right
