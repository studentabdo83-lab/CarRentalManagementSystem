package model;

public class Vehicle {
    private String id;
    private String brand;
    private String model;
    private int year;
    private double dailyPrice;
    private String typeId;
    private VehicleStatus status;
    private String image;

    public Vehicle() {
    }

    public Vehicle(String id, String brand, String model, int year, double dailyPrice, String typeId, VehicleStatus status) {
        this.id = id;
        this.brand = brand;
        this.model = model;
        this.year = year;
        this.dailyPrice = dailyPrice;
        this.typeId = typeId;
        this.status = status;
    }

    public Vehicle(String id, String brand, String model, int year, double dailyPrice, String typeId, VehicleStatus status, String image) {
        this(id, brand, model, year, dailyPrice, typeId, status);
        this.image = image;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public double getDailyPrice() {
        return dailyPrice;
    }

    public void setDailyPrice(double dailyPrice) {
        this.dailyPrice = dailyPrice;
    }

    public String getTypeId() {
        return typeId;
    }

    public void setTypeId(String typeId) {
        this.typeId = typeId;
    }

    public VehicleStatus getStatus() {
        return status;
    }

    public void setStatus(VehicleStatus status) {
        this.status = status;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }
}
