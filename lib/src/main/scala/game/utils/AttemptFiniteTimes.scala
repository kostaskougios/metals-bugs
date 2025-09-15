package game.utils

import scala.annotation.tailrec

object AttemptFiniteTimes:
  /** Runs f up to maxAttempts times or until f returns Some[R]. If all attempts fail, None is returned.
    *
    * @param maxAttempts
    *   max times to try
    * @param f
    *   function that should return Some[R] on successor None on failure.
    * @return
    *   Some[R] on success or None on failure.
    */
  @tailrec
  def attemptFiniteTimes[R](maxAttempts: Int)(f: => Option[R]): Option[R] =
    if maxAttempts <= 0 then None
    else
      val r = f
      if r.isEmpty then attemptFiniteTimes(maxAttempts - 1)(f) else r
