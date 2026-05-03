package com.shimali.modern.service;

/**
 * Java 21: Sealed classes + Pattern Matching for switch
 *
 * BEFORE: Verbose instanceof chains + explicit casts (error-prone)
 * AFTER:  Exhaustive switch with pattern matching — compiler-verified
 *
 * Benefits:
 *  - Compiler enforces all subtypes are handled (no missed cases)
 *  - No explicit casting — binding variables are already typed
 *  - Readable, concise, and null-safe
 */
public class ShapeCalculator {

    // Sealed interface — only these three can implement Shape
    sealed interface Shape permits Circle, Rectangle, Triangle {}

    record Circle(double radius) implements Shape {}
    record Rectangle(double width, double height) implements Shape {}
    record Triangle(double base, double height) implements Shape {}

    public double calculateArea(Shape shape) {
        // Pattern matching switch — exhaustive, no default needed
        return switch (shape) {
            case Circle c    -> Math.PI * c.radius() * c.radius();
            case Rectangle r -> r.width() * r.height();
            case Triangle t  -> 0.5 * t.base() * t.height();
        };
    }

    public String describeShape(Shape shape) {
        return switch (shape) {
            case Circle c    -> "Circle with radius %.2f".formatted(c.radius());
            case Rectangle r -> "Rectangle %.1fx%.1f".formatted(r.width(), r.height());
            case Triangle t  -> "Triangle base=%.1f height=%.1f".formatted(t.base(), t.height());
        };
    }

    // Guarded patterns — Java 21 feature
    public String classifyOrder(Object obj) {
        return switch (obj) {
            case Integer i when i < 0   -> "Negative number: " + i;
            case Integer i when i == 0  -> "Zero";
            case Integer i              -> "Positive number: " + i;
            case String s when s.isBlank() -> "Blank string";
            case String s               -> "String: " + s;
            case null                   -> "Null value";
            default                     -> "Unknown: " + obj.getClass().getSimpleName();
        };
    }
}
