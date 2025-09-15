package org.easygame.view.ui

import org.easygame.view.*

final case class Control(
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
      createProps: List[MiProp] = null,
      props: List[MiProp] = null,
      children: Seq[ModelIdentifiable] = null
  ): Control = copy(
    id = if id != null then id else this.id,
    createProps = if createProps != null then createProps ::: this.createProps else this.createProps,
    props = if props != null then props ::: this.props else this.props,
    children = if children != null then this.children ++ children else this.children
  )

trait InheritControl

enum SizeFlags:
  case SizeExpand
  case SizeExpandFill
  case SizeFill
  case SizeShrinkCenter

enum MouseFilter extends MiProp:
  override def propTypeId = MiPropType.MouseFilterValue
  case Stop
  case Pass
  case Ignore
