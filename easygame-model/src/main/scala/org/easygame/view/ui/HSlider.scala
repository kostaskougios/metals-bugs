package org.easygame.view.ui

import org.easygame.view.MiProp
import org.easygame.view.ModelIdentifiable

final case class HSlider(
    id: String,
    props: List[MiProp] = Nil,
    createProps: List[MiProp] = Nil,
    override val createIfNotInScene: Boolean = false
) extends UiComponent
    with InheritControl:
  override def withChildren(children: Seq[ModelIdentifiable]) = this

  def template(
      id: String = null,
      createProps: List[MiProp] = null,
      props: List[MiProp] = null
  ): HSlider = copy(
    id = if id != null then id else this.id,
    createProps = if createProps != null then createProps ::: this.createProps else this.createProps,
    props = if props != null then props ::: this.props else this.props
  )
