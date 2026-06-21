package mbeans;

import dataBaseUtils.DatabaseUtil;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;

public final class MonitoringContextListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent event) {
        MonitoringRegistry.registerMBeans();
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        MonitoringRegistry.unregisterMBeans();
        DatabaseUtil.shutdown();
    }
}
