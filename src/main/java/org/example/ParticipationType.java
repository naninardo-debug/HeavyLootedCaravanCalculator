package org.example;

public enum ParticipationType {
    CONQUEST(1.0),
    CONQUEST_PVE(0.5),
    DEFENSE(1.0 / 24.0);

    private final double points;

    ParticipationType(double points) {
        this.points = points;
    }

    public double getPoints() {
        return points;
    }
}
