package dungeonpulse.ca.gameplay

import org.junit.Assert.assertEquals
import org.junit.Test

class StarRatingCalculatorTest {
    @Test
    fun evaluatesZeroToThreeStarBoundaries() {
        val spec = CampaignCatalog.level(1)
        assertEquals(0, StarRatingCalculator.calculate(spec, false, 30f, 0, 6, 6, 1))
        assertEquals(1, StarRatingCalculator.calculate(spec, true, 500f, 200, 3, 6, 0))
        assertEquals(2, StarRatingCalculator.calculate(spec, true, 60f, 200, 3, 6, 0))
        assertEquals(3, StarRatingCalculator.calculate(spec, true, 60f, 10, 6, 6, 1))
    }
}
