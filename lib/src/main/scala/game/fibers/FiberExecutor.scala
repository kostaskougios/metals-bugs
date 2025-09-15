package game.fibers

import java.util.concurrent.*

import scala.util.Using.Releasable

import game.utils.LoggerFactory.loggerFor
import org.slf4j.Logger

// https://wiki.openjdk.org/display/loom/Getting+started
// https://openjdk.org/jeps/444
class FiberExecutor private (executorService: ExecutorService):
  private val logger = loggerFor(this)

  def submit[R](f: => R): Fiber[R] =
    val c: Callable[R] = () => f
    val fiber          = executorService.submit(c)
    Fiber(fiber)

  def submitWithExceptionLogging[R](logger: Logger)(f: => R): Fiber[R] =
    submit:
      try f
      catch
        case i: java.lang.InterruptedException => throw i // ignore
        case t: Throwable                      =>
          logger.error("An error occurred while executing a fiber", t)
          throw t

  def runAllAndAwait[R1, R2](f1: => R1, f2: => R2): (R1, R2) =
    val fib1 = submitWithExceptionLogging(logger)(f1)
    val r2   = f2
    (fib1.get(), r2)

  def runAllAndAwait[R1, R2, R3](f1: => R1, f2: => R2, f3: => R3): (R1, R2, R3) =
    val fib1 = submitWithExceptionLogging(logger)(f1)
    val fib2 = submitWithExceptionLogging(logger)(f2)
    val r3   = f3
    (fib1.get(), fib2.get(), r3)

  def runAllAndAwait[R1, R2, R3, R4](f1: => R1, f2: => R2, f3: => R3, f4: => R4): (R1, R2, R3, R4) =
    val fib1 = submitWithExceptionLogging(logger)(f1)
    val fib2 = submitWithExceptionLogging(logger)(f2)
    val fib3 = submitWithExceptionLogging(logger)(f3)
    val r4   = f4
    (fib1.get(), fib2.get(), fib3.get(), r4)

  def runAllAndAwait[R1, R2, R3, R4, R5](f1: => R1, f2: => R2, f3: => R3, f4: => R4, f5: => R5): (R1, R2, R3, R4, R5) =
    val fib1 = submitWithExceptionLogging(logger)(f1)
    val fib2 = submitWithExceptionLogging(logger)(f2)
    val fib3 = submitWithExceptionLogging(logger)(f3)
    val fib4 = submitWithExceptionLogging(logger)(f4)
    val r5   = f5
    (fib1.get(), fib2.get(), fib3.get(), fib4.get(), r5)

  def runAllAndAwait[R1, R2, R3, R4, R5, R6](f1: => R1, f2: => R2, f3: => R3, f4: => R4, f5: => R5, f6: => R6): (R1, R2, R3, R4, R5, R6) =
    val fib1 = submitWithExceptionLogging(logger)(f1)
    val fib2 = submitWithExceptionLogging(logger)(f2)
    val fib3 = submitWithExceptionLogging(logger)(f3)
    val fib4 = submitWithExceptionLogging(logger)(f4)
    val fib5 = submitWithExceptionLogging(logger)(f5)
    val r6   = f6
    (fib1.get(), fib2.get(), fib3.get(), fib4.get(), fib5.get(), r6)

  def runAllAndAwait[R1, R2, R3, R4, R5, R6, R7](f1: => R1, f2: => R2, f3: => R3, f4: => R4, f5: => R5, f6: => R6, f7: => R7): (R1, R2, R3, R4, R5, R6, R7) =
    val fib1 = submitWithExceptionLogging(logger)(f1)
    val fib2 = submitWithExceptionLogging(logger)(f2)
    val fib3 = submitWithExceptionLogging(logger)(f3)
    val fib4 = submitWithExceptionLogging(logger)(f4)
    val fib5 = submitWithExceptionLogging(logger)(f5)
    val fib6 = submitWithExceptionLogging(logger)(f6)
    val r7   = f7
    (fib1.get(), fib2.get(), fib3.get(), fib4.get(), fib5.get(), fib6.get(), r7)

  def shutdown(): Unit                       = executorService.shutdown()
  def shutdownNowAndAwaitTermination(): Unit =
    executorService.shutdownNow()
    executorService.awaitTermination(10, TimeUnit.SECONDS)

extension [A](fs: Seq[Fiber[A]])
  def awaitAll(): Seq[A] =
    fs.map(_.get())

object FiberExecutor:
  val fiberExecutor: FiberExecutor = apply()
  val NumOfCpuCores: Int           = Runtime.getRuntime.availableProcessors()

  def apply(): FiberExecutor =
    val executor = Executors.newVirtualThreadPerTaskExecutor
    new FiberExecutor(executor)

  given Releasable[FiberExecutor] = resource => resource.shutdown()

  def withFiberExecutor[R](f: FiberExecutor => R): R =
    val executor = Executors.newVirtualThreadPerTaskExecutor
    try
      val fe = new FiberExecutor(executor)
      f(fe)
    finally executor.shutdown()
