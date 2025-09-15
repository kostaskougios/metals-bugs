package org.easygame.view.ui

import org.easygame.model.TextureDef
import org.easygame.view.*

case class Item(text: String, icon: Option[TextureDef] = None)

trait ItemHandler extends Handler
