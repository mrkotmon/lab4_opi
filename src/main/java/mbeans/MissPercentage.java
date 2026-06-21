package mbeans;

public class MissPercentage implements MissPercentageMBean {
    private final PointsStatistics pointsStatistics;

    public MissPercentage(PointsStatistics pointsStatistics) {
        this.pointsStatistics = pointsStatistics;
    }

    @Override
    public double getMissPercentage() {
        long total = pointsStatistics.getTotalPoints();
        if (total == 0L) {
            return 0.0d;
        }
        return ((double) pointsStatistics.getMissPoints() / (double) total) * 100.0d;
    }
}
