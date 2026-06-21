package mbeans;

public interface PointsStatisticsMBean {
    long getTotalPoints();

    long getMissPoints();

    void reset();
}
