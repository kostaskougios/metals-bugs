package game.fibers

import java.util.concurrent.atomic.AtomicReference

import scala.annotation.tailrec

import game.fibers.FiberExecutor.fiberExecutor
import org.slf4j.Logger

class Worker[IN, OUT](calc: IN => OUT):
  private val inRef                         = new AtomicReference[IN]()
  private val outRef                        = new AtomicReference[OUT]()
  @volatile protected var terminateFlag     = false
  @volatile protected var isFiberTerminated = false

  def newIn(in: IN): Unit =
    if isFiberTerminated then throw IllegalStateException("The fiber for this worker is terminated. Can't accept new IN value.")
    inRef.set(in)

  def setInOnlyIfInIsNotSetAlready(in: IN): Unit =
    if inRef.get() == null then newIn(in)

  @tailrec
  final def lastOut: OUT =
    val out = outRef.get()
    if out == null then
      Thread.sleep(1)
      lastOut
    else out

  private val lastConsumedRef = new AtomicReference[OUT]()
  def consumeOut: Option[OUT] =
    val o = lastOut
    if o.asInstanceOf[AnyRef].eq(lastConsumedRef.get().asInstanceOf[AnyRef]) then None
    else
      lastConsumedRef.set(o)
      Some(o)

  def consumeOutNoWait: Option[OUT] =
    val o = outRef.get()
    if o.asInstanceOf[AnyRef].eq(lastConsumedRef.get().asInstanceOf[AnyRef]) then None
    else
      lastConsumedRef.set(o)
      Some(o)

  /** @return
    *   true if there is an OUT calculated and ready. This is useful before the initial value is calculated. It will be always true afterwards.
    */
  def outReady: Boolean = outRef.get() != null

  protected def runInsideAFiber(): Unit =
    var lastIn: IN = null.asInstanceOf[IN]
    try
      while !terminateFlag do
        val in = inRef.get()

        val areEq = in.asInstanceOf[AnyRef].eq(lastIn.asInstanceOf[AnyRef])
        if !areEq then
          val newOut = calc(in)
          outRef.set(newOut)
          lastIn = in
        else Thread.sleep(1)
    finally
      isFiberTerminated = true

  def terminate(): Unit =
    terminateFlag = true

  def fiberTerminated: Boolean = isFiberTerminated

object Worker:
  def submitWithExceptionLogging[IN, OUT](logger: Logger)(calc: IN => OUT): Worker[IN, OUT] =
    val w = new Worker[IN, OUT](calc)
    fiberExecutor.submitWithExceptionLogging(logger):
      w.runInsideAFiber()
    w
