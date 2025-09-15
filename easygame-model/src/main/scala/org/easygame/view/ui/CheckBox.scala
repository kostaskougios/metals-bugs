package org.easygame.view.ui

import org.easygame.view.*

final case class CheckBox(
    id: String,
    props: List[MiProp] = Nil,
    createProps: List[MiProp] = Nil,
    override val createIfNotInScene: Boolean = false,
    handler: CheckBoxHandler = null
) extends UiComponent
    with InheritControl:
  override def withChildren(children: Seq[ModelIdentifiable]) = ???

  def template(
      id: String = null,
      createProps: List[MiProp] = null,
      props: List[MiProp] = null
  ): CheckBox = copy(
    id = if id != null then id else this.id,
    createProps = if createProps != null then createProps ::: this.createProps else this.createProps,
    props = if props != null then props ::: this.props else this.props
  )

trait CheckBoxHandler extends Handler
