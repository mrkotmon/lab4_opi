package utils;

import dataBaseUtils.DatabaseUtil;
import dataBaseUtils.ResultDAO;
import dataBaseUtils.ResultEntity;

import java.time.LocalDateTime;

/**
 * Воспроизводимый сценарий для профилирования JDBC/HSQLDB.
 *
 * Оптимизированный режим:
 *   java -Dlab3.db.path=./data/profile-fixed -cp "build/classes:lib/*" \
 *        utils.DatabasePerformanceScenario 100
 *
 * Исходный проблемный режим:
 *   java -Dlab3.db.path=./data/profile-legacy \
 *        -Dlab3.db.shutdownOnLastConnection=true \
 *        -cp "build/classes:lib/*" utils.DatabasePerformanceScenario 100
 */
public final class DatabasePerformanceScenario {
    private DatabasePerformanceScenario() {
    }

    public static void main(String[] args) {
        int iterations = parseIterations(args);
        ResultDAO dao = new ResultDAO();
        dao.clear();

        long started = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            double x = (i % 9) - 4.0;
            double y = (i % 8) - 4.0;
            double r = 2.0;
            boolean hit = HitChecker.hit(x, y, r);
            dao.save(new ResultEntity(x, y, r, hit, LocalDateTime.now()));
        }
        long elapsedNanos = System.nanoTime() - started;

        double elapsedMs = elapsedNanos / 1_000_000.0d;
        double averageMs = elapsedMs / iterations;
        System.out.printf("JDBC URL: %s%n", DatabaseUtil.getUrlForDiagnostics());
        System.out.printf("Operations: %d%n", iterations);
        System.out.printf("Elapsed: %.3f ms%n", elapsedMs);
        System.out.printf("Average: %.3f ms/op%n", averageMs);

        DatabaseUtil.shutdown();
    }

    private static int parseIterations(String[] args) {
        if (args.length == 0) {
            return 100;
        }
        try {
            int value = Integer.parseInt(args[0]);
            return value > 0 ? value : 100;
        } catch (NumberFormatException ignored) {
            return 100;
        }
    }
}
