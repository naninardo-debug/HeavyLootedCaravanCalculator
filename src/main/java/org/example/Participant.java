package org.example;

public class Participant {
    private String name;
    private double totalMaterials;

    public Participant(String name) {
        this.name = name;
        this.totalMaterials = 0.0;
    }

    public String getName() {
        return name;
    }

    public void addMaterials(double materials) {
        this.totalMaterials += materials;
    }

    public double getTotalMaterials() {
        return totalMaterials;
    }
}
