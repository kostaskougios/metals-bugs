package org.easygame.view.ui

import org.easygame.view.*

final case class ItemList(
    id: String,
    props: List[MiProp] = Nil,
    createProps: List[MiProp] = Nil,
    override val createIfNotInScene: Boolean = false
) extends UiComponent
    with InheritControl:
  override def withChildren(children: Seq[ModelIdentifiable]) = this

trait OnItemSelectedHandler  extends Handler
trait OnMultiSelectedHandler extends Handler
