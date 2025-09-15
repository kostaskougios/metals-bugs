package game.utils

object Os:
  val osName    = System.getProperty("os.name").toLowerCase
  val isMac     = osName.contains("mac")
  val isWindows = osName.contains("win")
