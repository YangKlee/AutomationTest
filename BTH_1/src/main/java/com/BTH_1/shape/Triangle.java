package com.BTH_1.shape;

/**
 * Triangle shape defined by its base and height.
 */
public class Triangle extends Shape {
    private float base;
    private float height;

    /**
     * Constructs a triangle with the given name.
     *
     * @param n shape name
     */
    public Triangle(String n) {
        super(n);
    }

    /**
     * Constructs a triangle with the given name, base, and height.
     *
     * @param n shape name
     * @param b triangle base
     * @param h triangle height
     */
    public Triangle(String n, float b, float h) {
        super(n);
        base = b;
        height = h;
    }

    /**
     * Returns the triangle base.
     *
     * @return triangle base
     */
    public float getBase() {
        return base;
    }

    /**
     * Returns the triangle height.
     *
     * @return triangle height
     */
    public float getHeight() {
        return height;
    }

    /**
     * Sets the triangle base.
     *
     * @param b triangle base
     */
    public void setBase(float b) {
        base = b;
    }

    /**
     * Sets the triangle height.
     *
     * @param h triangle height
     */
    public void setHeight(float h) {
        height = h;
    }

    @Override
    public float getArea() {
        return ((float) 0.5 * base * height);
    }
}
