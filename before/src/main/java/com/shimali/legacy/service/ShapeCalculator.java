package com.shimali.legacy.service;

// Java 8 style: verbose instanceof + casting, no pattern matching
public class ShapeCalculator {

    public double calculateArea(Object shape) {
        if (shape instanceof Circle) {
            Circle circle = (Circle) shape;  // explicit cast
            return Math.PI * circle.getRadius() * circle.getRadius();
        } else if (shape instanceof Rectangle) {
            Rectangle rect = (Rectangle) shape;
            return rect.getWidth() * rect.getHeight();
        } else if (shape instanceof Triangle) {
            Triangle tri = (Triangle) shape;
            return 0.5 * tri.getBase() * tri.getHeight();
        } else {
            throw new IllegalArgumentException("Unknown shape: " + shape);
        }
    }

    public String describeShape(Object shape) {
        if (shape instanceof Circle) {
            return "Circle with radius " + ((Circle) shape).getRadius();
        } else if (shape instanceof Rectangle) {
            Rectangle r = (Rectangle) shape;
            return "Rectangle " + r.getWidth() + "x" + r.getHeight();
        } else {
            return "Unknown shape";
        }
    }

    // Nested classes simulating sealed hierarchy (pre-Java 17)
    static class Circle {
        private final double radius;
        Circle(double radius) { this.radius = radius; }
        double getRadius() { return radius; }
    }

    static class Rectangle {
        private final double width, height;
        Rectangle(double width, double height) { this.width = width; this.height = height; }
        double getWidth() { return width; }
        double getHeight() { return height; }
    }

    static class Triangle {
        private final double base, height;
        Triangle(double base, double height) { this.base = base; this.height = height; }
        double getBase() { return base; }
        double getHeight() { return height; }
    }
}
