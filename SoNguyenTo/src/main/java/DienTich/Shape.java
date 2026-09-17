package DienTich;

abstract class Shape {
    private String name;
    public Shape(String n) {name = n;}
    public String getName() {return name;}
    public void setName(String n) {name = n;}
    abstract public float getArea();
}
