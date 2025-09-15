package org.easygame.view.ui

import org.easygame.view.*

final case class GridContainer(
    id: String,
    props: List[MiProp] = Nil,
    createProps: List[MiProp] = Nil,
    override val children: Seq[ModelIdentifiable] = Nil,
    override val createIfNotInScene: Boolean = false
) extends UiComponent
    with InheritControl:
  override def withChildren(children: Seq[ModelIdentifiable]) = copy(children = children)

  def template(
      id: String = null,
      createProps: MiProp | List[MiProp] = null,
      props: MiProp | List[MiProp] = null,
      children: Seq[ModelIdentifiable] = null
  ): GridContainer = copy(
    id = if id != null then id else this.id,
    createProps = if createProps != null then MiProp.append(createProps, this.createProps) else this.createProps,
    props = if props != null then MiProp.append(props, this.props) else this.props,
    children = if children != null then this.children ++ children else this.children
  )
