package org.easygame.view

case class Unchanged(id: String) extends ModelIdentifiable:
  override def unchanged                                                         = true
  override def withChildren(children: Seq[ModelIdentifiable]): ModelIdentifiable = throw IllegalStateException(
    s"id=$id is Unchanged and cant contain children=$children"
  )
  override def props: List[MiProp]                                               = throw IllegalStateException(s"id=$id is Unchanged and doesn't contain props")
  override def createProps: List[MiProp] = throw IllegalStateException(s"id=$id is Unchanged and doesn't contain createProps")

  def template(
      id: String = null
  ): Unchanged = copy(
    id = if id != null then id else this.id
  )
