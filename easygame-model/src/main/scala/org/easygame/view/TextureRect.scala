package org.easygame.view

import org.easygame.model.TextureDef
import org.easygame.view.ui.InheritControl
import org.easygame.view.ui.MouseEnteredHandler
import org.easygame.view.ui.MouseExitedHandler

final case class TextureRect(
    id: String,
    props: List[MiProp] = Nil, // TextureProp(textureDef)
    createProps: List[MiProp] = Nil,
    mouseEnteredHandler: MouseEnteredHandler = null,
    mouseExitedHandler: MouseExitedHandler = null
) extends ModelIdentifiable
    with InheritControl:
  override def withChildren(children: Seq[ModelIdentifiable]) = this

  def template(
      id: String = null,
      texture: TextureDef = null,
      createProps: MiProp | List[MiProp] = null,
      props: MiProp | List[MiProp] = null
  ): TextureRect = copy(
    id = if id != null then id else this.id,
    createProps = if createProps != null || texture != null then MiProp.append(texture, createProps, this.createProps) else this.createProps,
    props = if props != null then MiProp.append(props, this.props) else this.props
  )
