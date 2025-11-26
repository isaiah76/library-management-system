package com.librarysystem;

import java.awt.Color;

public class ChartData {
    private String label;
    private double value;
    private Color color;

    public ChartData(String label, double value, Color color) {
        this.label = label;
        this.value = value;
        this.color = color;
    }

    public String getLabel() { return label; }
    public double getValue() { return value; }
    public Color getColor() { return color; }
}
