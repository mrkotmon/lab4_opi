package mbeans;

import javax.management.MBeanServer;
import javax.management.ObjectName;
import java.lang.management.ManagementFactory;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class MonitoringRegistry {
    public static final String POINTS_STATISTICS_NAME = "lab3.web:type=PointsStatistics";
    public static final String MISS_PERCENTAGE_NAME = "lab3.web:type=MissPercentage";

    private static final Logger LOGGER = Logger.getLogger(MonitoringRegistry.class.getName());
    private static final PointsStatistics POINTS_STATISTICS = new PointsStatistics();
    private static final MissPercentage MISS_PERCENTAGE = new MissPercentage(POINTS_STATISTICS);

    private MonitoringRegistry() {
    }

    public static PointsStatistics getPointsStatistics() {
        return POINTS_STATISTICS;
    }

    public static synchronized void registerMBeans() {
        try {
            MBeanServer server = ManagementFactory.getPlatformMBeanServer();
            registerOrReplace(server, new ObjectName(POINTS_STATISTICS_NAME), POINTS_STATISTICS);
            registerOrReplace(server, new ObjectName(MISS_PERCENTAGE_NAME), MISS_PERCENTAGE);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Cannot register monitoring MBeans", e);
        }
    }

    public static synchronized void unregisterMBeans() {
        try {
            MBeanServer server = ManagementFactory.getPlatformMBeanServer();
            unregisterIfExists(server, new ObjectName(POINTS_STATISTICS_NAME));
            unregisterIfExists(server, new ObjectName(MISS_PERCENTAGE_NAME));
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Cannot unregister monitoring MBeans", e);
        }
    }

    private static void registerOrReplace(MBeanServer server, ObjectName objectName, Object mBean) throws Exception {
        unregisterIfExists(server, objectName);
        server.registerMBean(mBean, objectName);
    }

    private static void unregisterIfExists(MBeanServer server, ObjectName objectName) throws Exception {
        if (server.isRegistered(objectName)) {
            server.unregisterMBean(objectName);
        }
    }
}
