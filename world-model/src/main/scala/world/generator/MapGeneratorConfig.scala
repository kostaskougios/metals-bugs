package world.generator

case class MapGeneratorConfig(
    yStep: Int = 20, // when creating the map outline, what would be the max dy for the next step
    waterBodies: Int = 4,
    mudBodies: Int = 32,
    mudBodiesChangePerDistanceModifier: Double = 0.2,
    snowAboveHeight: Int = 14,
    landmarks: Int = 16,
    ironBodies: Int = 12,
    ironBodiesSpreadProbability: Double = 0.7,
    ironBodyMaxRange: Int = 10,
    stoneBodies: Int = 12,
    stoneBodiesSpreadProbability: Double = 0.9,
    stoneBodyMaxRange: Int = 10,
    coalBodies: Int = 12,
    coalBodiesSpreadProbability: Double = 0.7,
    coalBodyMaxRange: Int = 12
)
