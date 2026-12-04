package com.BTH_1.shape;

/**
 * Circle shape defined by its radius.
 */
public class Circle extends Shape {
    private float radius;

    /**
     * Constructs a circle with the given name.
     *
     * @param n shape name
     */
    public Circle(String n) {
        super(n);
    }

    /**
     * Constructs a circle with the given name and radius.
     *
     * @param n shape name
     * @param r circle radius
     */
    public Circle(String n, float r) {
        super(n);
        radius = r;
    }

    /**
     * Returns the circle radius.
     *
     * @return circle radius
     */
    public float getRadius() {
        return radius;
    }

    /**
     * Sets the circle radius.
     *
     * @param r circle radius
     */
    public void setRadius(float r) {
        radius = r;
    }

    @Override
    public float getArea() {
        return ((float) Math.PI * radius * radius);
    }
}
