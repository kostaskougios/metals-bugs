package org.easygame.view.ui
import org.easygame.view.*

final case class Label(
    id: String,
    props: List[MiProp] = Nil,
    createProps: List[MiProp] = Nil,
    override val createIfNotInScene: Boolean = false
) extends UiComponent
    with InheritControl:
  override def withChildren(children: Seq[ModelIdentifiable]) = this
  def template(
      id: String = null,
      text: String = null,
      textCanChange: Boolean = false,
      createProps: MiProp | List[MiProp] = null,
      props: MiProp | List[MiProp] = null
  ): Label =
    val ps0 = if props != null then MiProp.append(props, this.props) else this.props
    val ps1 = if textCanChange then TextProp(text) :: ps0 else ps0
    val txt = if textCanChange then null else text
    copy(
      id = if id != null then id else this.id,
      createProps = if createProps != null || txt != null then MiProp.append(txt, createProps, this.createProps) else this.createProps,
      props = ps1
    )
