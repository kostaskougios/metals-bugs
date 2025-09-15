package world.model

enum WeatherModifications(val moveCostMultiplier: Int):
  case None extends WeatherModifications(1)
  case Snow extends WeatherModifications(3)
