package game.fibers

import java.util.concurrent.atomic.AtomicInteger

import game.AbstractFunSuite
import game.utils.LoggerFactory

class WorkerTest extends AbstractFunSuite:
  val logger = LoggerFactory.loggerFor(this)

  test("lastOut initial call"):
    val w = Worker.submitWithExceptionLogging[Int, String](logger)(_.toString)
    w.newIn(5)
    w.lastOut should be("5")
    w.terminate()

  test("fiber terminates"):
    val w = Worker.submitWithExceptionLogging[Int, String](logger): in =>
      in.toString
    w.terminate()
    eventually:
      w.fiberTerminated should be(true)

  test("lastOut second call"):
    val w = Worker.submitWithExceptionLogging[Int, String](logger)(_.toString)
    w.newIn(5)
    w.lastOut should be("5")
    w.newIn(8)
    eventually:
      w.lastOut should be("8")

  test("series of calculations"):
    val w = Worker.submitWithExceptionLogging[Int, String](logger)(_.toString)
    w.newIn(5)
    w.lastOut should be("5")
    w.newIn(8)
    w.newIn(10)
    eventually:
      w.lastOut should (be("10") or be("8"))

  test("calling lastOut without new input"):
    val count = AtomicInteger(0)
    val w     = Worker.submitWithExceptionLogging[Int, String](logger): in =>
      count.incrementAndGet()
      in.toString
    w.newIn(5)
    w.lastOut
    w.newIn(8)
    eventually:
      w.lastOut should be("8")

    w.lastOut should be("8")
    Thread.sleep(10)
    w.lastOut should be("8")
    count.get() should be(2)

  test("setInOnlyIfInIsNotSetAlready"):
    val w = Worker.submitWithExceptionLogging[Int, String](logger)(_.toString)
    w.newIn(5)
    w.setInOnlyIfInIsNotSetAlready(8)
    w.lastOut should be("5")
    w.terminate()

  test("consumeOut"):
    val w = Worker.submitWithExceptionLogging[Int, String](logger)(_.toString)
    w.newIn(5)
    w.consumeOut should be(Some("5"))
    w.consumeOut should be(None)
    w.newIn(8)
    eventually:
      w.consumeOut should be(Some("8"))
    w.consumeOut should be(None)
    w.newIn(18)
    eventually:
      w.consumeOut should be(Some("18"))
    w.consumeOut should be(None)

  test("consumeOutNoWait"):
    val w = Worker.submitWithExceptionLogging[Int, String](logger)(_.toString)
    w.consumeOutNoWait should be(None)
    w.newIn(5)
    eventually:
      w.consumeOutNoWait should be(Some("5"))
    w.consumeOutNoWait should be(None)
    w.newIn(15)
    eventually:
      w.consumeOutNoWait should be(Some("15"))
