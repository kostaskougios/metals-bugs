package org.easygame.view.templates
import scala.annotation.targetName

import org.easygame.view.ModelIdentifiable

class Template:
  private val b = List.newBuilder[ModelIdentifiable]

  def include(l: List[ModelIdentifiable]): Unit = b ++= l
  def include(mi: ModelIdentifiable): Unit      = b += mi

object Template:
  def apply(f: Template ?=> Unit): List[ModelIdentifiable] =
    val t = new Template()
    f(using t)
    t.b.result()

  infix def include(mi: ModelIdentifiable)(using template: Template): Unit                    = template.include(mi)
  @targetName("includeListIf")
  def includeIf(cond: Boolean)(l: => List[ModelIdentifiable])(using template: Template): Unit = if cond then template.include(l)
  def includeIf(cond: Boolean)(mi: => ModelIdentifiable)(using template: Template): Unit      = if cond then template.include(mi)
