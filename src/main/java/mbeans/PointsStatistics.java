package mbeans;

import javax.management.MBeanNotificationInfo;
import javax.management.Notification;
import javax.management.NotificationBroadcasterSupport;
import java.util.concurrent.atomic.AtomicLong;

public class PointsStatistics extends NotificationBroadcasterSupport implements PointsStatisticsMBean {
    public static final String MULTIPLE_OF_TEN_NOTIFICATION_TYPE = "lab3.points.total.multipleOfTen";

    private final AtomicLong totalPoints = new AtomicLong();
    private final AtomicLong missPoints = new AtomicLong();
    private final AtomicLong notificationSequence = new AtomicLong();

    public void registerPoint(boolean hit) {
        long total = totalPoints.incrementAndGet();
        if (!hit) {
            missPoints.incrementAndGet();
        }

        if (total % 10 == 0) {
            Notification notification = new Notification(
                    MULTIPLE_OF_TEN_NOTIFICATION_TYPE,
                    this,
                    notificationSequence.incrementAndGet(),
                    System.currentTimeMillis(),
                    "Total points count became multiple of 10: " + total
            );
            notification.setUserData(total);
            sendNotification(notification);
        }
    }

    public void setCounters(long total, long misses) {
        long safeTotal = Math.max(0L, total);
        long safeMisses = Math.max(0L, Math.min(misses, safeTotal));
        totalPoints.set(safeTotal);
        missPoints.set(safeMisses);
    }

    @Override
    public long getTotalPoints() {
        return totalPoints.get();
    }

    @Override
    public long getMissPoints() {
        return missPoints.get();
    }

    @Override
    public void reset() {
        totalPoints.set(0L);
        missPoints.set(0L);
    }

    @Override
    public MBeanNotificationInfo[] getNotificationInfo() {
        String[] types = new String[]{MULTIPLE_OF_TEN_NOTIFICATION_TYPE};
        String name = Notification.class.getName();
        String description = "Notification emitted when total points count is a multiple of 10";
        return new MBeanNotificationInfo[]{new MBeanNotificationInfo(types, name, description)};
    }
}
