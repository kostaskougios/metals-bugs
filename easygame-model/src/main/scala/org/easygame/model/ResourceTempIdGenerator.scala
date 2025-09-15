package org.easygame.model

import java.util.concurrent.atomic.AtomicInteger

object ResourceTempIdGenerator:
  private val id    = AtomicInteger(0)
  def nextId(): Int = id.incrementAndGet()
