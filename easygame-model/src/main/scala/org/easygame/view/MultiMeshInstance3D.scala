package org.easygame.view

import org.easygame.model.Vector3d

// NYI in RenderController
case class MultiMeshInstance3D(
    id: String,
    modelName: String,
    transforms: Array[Transform3D],
    props: List[MiProp] = Nil,
    createProps: List[MiProp] = Nil,
    override val children: Seq[ModelIdentifiable] = Nil,
    fastEquals: Boolean =
      true // if true, super.equals will be used (i.e. during Diff), if false equals() will be always false. Useful to bypass Diff and always render this
) extends ModelIdentifiable:
  override def withChildren(children: Seq[ModelIdentifiable]) = copy(children = children)

  override def equals(obj: Any) = fastEquals && super.equals(obj)
  def template(
      id: String = null,
      createProps: List[MiProp] = null,
      props: List[MiProp] = null,
      children: Seq[ModelIdentifiable] = null
  ): MultiMeshInstance3D = copy(
    id = if id != null then id else this.id,
    createProps = if createProps != null then createProps ::: this.createProps else this.createProps,
    props = if props != null then props ::: this.props else this.props,
    children = if children != null then this.children ++ children else this.children
  )

case class Transform3D(position: Vector3d, rotation: Vector3d, scale: Vector3d)
