package org.easygame.view

import game.AbstractFunSuite
import org.easygame.model.EasyGameModelBuilders.*
import org.easygame.util.PropDiff

class RenderStateTest extends AbstractFunSuite:
  val renderState = RenderState()
  import renderState.doRender

  def toRenderChild(l: ModelIdentifiable*): RenderChild =
    RenderChild(Nil, l.map(mi => RenderNode(mi, true, PropDiff.Empty, toRenderChild(mi.children*))).toList, false)

  test("removed MIs shallow"):
    doRender(
      toRenderChild(sceneInstance("1"), sceneInstance("2")),
      List(sceneInstance("1"))
    ).toRemove.map(_.id).toSet should be(Set("2"))

  test("removed MIs deep"):
    doRender(
      toRenderChild(sceneInstance("1", children = Seq(sceneInstance("2")))),
      List(sceneInstance("1"))
    ).toRender
      .map(_.children)
      .flatMap(_.toRemove) should be(Seq(sceneInstance("2")))

  test("toRender nodesToCreate"):
    val l: List[ModelIdentifiable] = doRender(
      toRenderChild(),
      List(sceneInstance("1"))
    ).toRender.filter(_.create).map(_.mi)
    l should be(Seq(sceneInstance("1")))

  test("toRender when not changed"):
    val r = doRender(
      toRenderChild(sceneInstance()),
      List(sceneInstance())
    ).toRender
    r.flatMap(_.changedProps.added) should be(Nil)
    r.flatMap(_.changedProps.removed) should be(Nil)

  test("toRender when not changed ignoring children"):
    val r = doRender(
      toRenderChild(sceneInstance(children = Seq(sceneInstance("child")))),
      List(sceneInstance())
    ).toRender
    r.flatMap(_.changedProps.added) should be(Nil)
    r.flatMap(_.changedProps.removed) should be(Nil)
