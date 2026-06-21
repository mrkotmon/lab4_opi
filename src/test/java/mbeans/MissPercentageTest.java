package mbeans;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class MissPercentageTest {
    @Test
    public void returnsZeroWhenThereAreNoPoints() {
        PointsStatistics statistics = new PointsStatistics();
        MissPercentage percentage = new MissPercentage(statistics);

        assertEquals(0.0d, percentage.getMissPercentage(), 0.000001d);
    }

    @Test
    public void calculatesMissPercentage() {
        PointsStatistics statistics = new PointsStatistics();
        statistics.setCounters(5L, 2L);
        MissPercentage percentage = new MissPercentage(statistics);

        assertEquals(40.0d, percentage.getMissPercentage(), 0.000001d);
    }
}
