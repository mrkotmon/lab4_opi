package mbeans;

import org.junit.Test;

import javax.management.Notification;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.assertEquals;

public class PointsStatisticsTest {
    @Test
    public void countsPointsAndMisses() {
        PointsStatistics statistics = new PointsStatistics();

        statistics.registerPoint(true);
        statistics.registerPoint(false);
        statistics.registerPoint(false);

        assertEquals(3L, statistics.getTotalPoints());
        assertEquals(2L, statistics.getMissPoints());
    }

    @Test
    public void sendsNotificationAtEveryMultipleOfTen() throws Exception {
        PointsStatistics statistics = new PointsStatistics();
        AtomicInteger notifications = new AtomicInteger();
        AtomicLong lastTotal = new AtomicLong();

        statistics.addNotificationListener((notification, handback) -> {
            notifications.incrementAndGet();
            Notification jmxNotification = notification;
            lastTotal.set(((Number) jmxNotification.getUserData()).longValue());
        }, null, null);

        for (int i = 0; i < 20; i++) {
            statistics.registerPoint(true);
        }

        assertEquals(2, notifications.get());
        assertEquals(20L, lastTotal.get());
    }

    @Test
    public void normalizesInitialCountersAndResetsThem() {
        PointsStatistics statistics = new PointsStatistics();
        statistics.setCounters(5L, 8L);

        assertEquals(5L, statistics.getTotalPoints());
        assertEquals(5L, statistics.getMissPoints());

        statistics.reset();
        assertEquals(0L, statistics.getTotalPoints());
        assertEquals(0L, statistics.getMissPoints());
    }
}
