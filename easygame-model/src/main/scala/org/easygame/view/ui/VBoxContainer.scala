package org.easygame.view.ui

import org.easygame.view.MiProp
import org.easygame.view.ModelIdentifiable

case class VBoxContainer(
    id: String,
    props: List[MiProp] = Nil,
    createProps: List[MiProp] = Nil,
    override val children: Seq[ModelIdentifiable] = Nil,
    override val createIfNotInScene: Boolean = false
) extends UiComponent
    with InheritControl:
  override def withChildren(children: Seq[ModelIdentifiable]) = copy(children = children)
