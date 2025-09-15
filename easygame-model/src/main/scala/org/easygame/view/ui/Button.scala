package org.easygame.view.ui

import org.easygame.view.*
final case class Button(
    id: String,
    props: List[MiProp] = Nil,
    createProps: List[MiProp] = Nil,
    override val createIfNotInScene: Boolean = false,
    override val children: Seq[ModelIdentifiable] = Nil
) extends UiComponent
    with InheritControl:
  override def withChildren(children: Seq[ModelIdentifiable]) = copy(children = children)

  def template(
      id: String = null,
      text: String = null,
      createProps: MiProp | List[MiProp] = null,
      props: MiProp | List[MiProp] = null,
      children: Seq[ModelIdentifiable] = null
  ): Button = copy(
    id = if id != null then id else this.id,
    createProps = if createProps != null || text != null then MiProp.append(text, createProps, this.createProps) else this.createProps,
    props = if props != null then MiProp.append(props, this.props) else this.props,
    children = if children != null then this.children ++ children else this.children
  )

trait ButtonHandler extends Handler
