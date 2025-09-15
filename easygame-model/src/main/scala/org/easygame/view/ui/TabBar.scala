package org.easygame.view.ui

import org.easygame.view.MiProp
import org.easygame.view.ModelIdentifiable

case class TabBar(
    id: String,
    props: List[MiProp] = Nil,
    createProps: List[MiProp] = Nil,
    override val createIfNotInScene: Boolean = false,
    override val children: Seq[ModelIdentifiable] = Nil
) extends UiComponent
    with InheritControl:
  override def withChildren(children: Seq[ModelIdentifiable]): TabBar = copy(children = children)
