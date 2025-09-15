package org.easygame.view.ui

import org.easygame.view.MiProp
import org.easygame.view.MiPropType

enum LayoutPreset extends MiProp:
  override def propTypeId = MiPropType.LayoutPreset
  case PresetFullRect
