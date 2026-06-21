package dataBaseUtils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;
import utils.Messages;

public final class DatabaseUtil {
    public static final String DATABASE_PATH_PROPERTY = "lab3.db.path";
    public static final String LEGACY_AUTO_SHUTDOWN_PROPERTY = "lab3.db.shutdownOnLastConnection";

    private static final Logger LOGGER = Logger.getLogger(DatabaseUtil.class.getName());
    private static final String DEFAULT_DATABASE_PATH = "./data/pointsdb";
    private static final String URL = buildUrl();
    private static final String USER = "sa";
    private static final String PASSWORD = "";

    static {
        try {
            Class.forName("org.hsqldb.jdbcDriver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(Messages.get("error.db.driver"), e);
        }
    }

    private DatabaseUtil() {
    }

    private static String buildUrl() {
        String databasePath = System.getProperty(DATABASE_PATH_PROPERTY, DEFAULT_DATABASE_PATH);
        StringBuilder url = new StringBuilder("jdbc:hsqldb:file:").append(databasePath);

        // Режим оставлен только для воспроизведения исходной проблемы производительности.
        // В обычной работе база должна жить до остановки веб-приложения.
        if (Boolean.getBoolean(LEGACY_AUTO_SHUTDOWN_PROPERTY)) {
            url.append(";shutdown=true");
        }
        return url.toString();
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * Корректно завершает работу файловой базы при остановке веб-приложения.
     * Повторный вызов безопасно игнорируется.
     */
    public static void shutdown() {
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("SHUTDOWN");
        } catch (SQLException e) {
            LOGGER.log(Level.FINE, "Database is already closed or cannot be shut down", e);
        }
    }

    public static String getUrlForDiagnostics() {
        return URL;
    }
}
