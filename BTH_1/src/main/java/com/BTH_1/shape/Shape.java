package com.BTH_1.shape;

/**
 * Abstract base class representing a geometric shape.
 */
public abstract class Shape {
    private String name;

    /**
     * Constructs a shape with the given name.
     *
     * @param n shape name
     */
    public Shape(String n) {
        name = n;
    }

    /**
     * Returns the shape name.
     *
     * @return shape name
     */
    public String getName() {
        return name;
    }

    /**
     * Updates the shape name.
     *
     * @param n new shape name
     */
    public void setName(String n) {
        name = n;
    }

    /**
     * Computes the area of this shape.
     *
     * @return shape area
     */
    public abstract float getArea();
}
