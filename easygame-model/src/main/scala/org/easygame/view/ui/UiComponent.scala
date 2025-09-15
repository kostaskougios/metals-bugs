package org.easygame.view.ui

import game.collections.FastList.listOf
import game.collections.prependIfLazy
import org.easygame.view.*

trait UiComponent extends ModelIdentifiable

object UiComponent:
  def control(
      id: String,
      visible: Boolean,
      visibilityCanChange: Boolean = false,
      createProps: List[MiProp] = Nil,
      childrenIfVisible: => Seq[ModelIdentifiable] = Nil
  ): Control =
    Control(
      id,
      createProps = if visibilityCanChange then createProps else VisibilityProp(visible) :: createProps,
      props = if visibilityCanChange then listOf(VisibilityProp(visible)) else Nil,
      children = if visible then childrenIfVisible else Nil
    )

  def label(id: String, text: String, textCanChange: Boolean = false, visible: Boolean = true): Label =
    val textProp        = TextProp(text)
    val visibilityProps = listOf(VisibilityProp(visible))
    Label(id, createProps = if textCanChange then visibilityProps else textProp :: visibilityProps, props = if textCanChange then listOf(textProp) else Nil)

  def lineEdit(id: String, text: String, handler: LineEditHandler = null, finishEditingHandler: LineEditHandler = null): LineEdit = LineEdit(
    id,
    createProps = listOf(
      TextProp(text)
    ).prependIfLazy(handler != null, handler).prependIfLazy(finishEditingHandler != null, FinishEditingHandlerProp(finishEditingHandler))
  )

  def button(
      id: String,
      visible: Boolean = true,
      visibilityCanChange: Boolean = false,
      handler: ButtonHandler = null,
      createProps: List[MiProp] = Nil
  ): Button =
    val createProps0 = if handler != null then handler :: createProps else createProps
    val createProps1 = if visibilityCanChange then createProps0 else VisibilityProp(visible) :: createProps0
    Button(id, createProps = createProps1, props = if visibilityCanChange then listOf(VisibilityProp(visible)) else Nil)

  def optionButton(id: String, items: ListItemsProp, selected: Int | Seq[Int], selectedCanChange: Boolean = false, handler: ItemHandler = null): OptionButton =
    val sel = selected match
      case i: Int      => listOf(i)
      case s: Seq[Int] => s

    val selProp = SelectedProp(sel)
    OptionButton(
      id,
      createProps = listOf(items, selProp).prependIfLazy(handler != null, handler),
      props = if selectedCanChange then listOf(selProp) else Nil
    )

  def checkButton(id: String, visible: Boolean = true, pressed: Boolean = false, handler: CheckBoxHandler = null): CheckButton =
    CheckButton(
      id,
      createProps = listOf(VisibilityProp(visible), ButtonPressedProp(pressed), handler)
    )
