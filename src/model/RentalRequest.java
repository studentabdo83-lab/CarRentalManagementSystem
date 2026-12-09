package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class RentalRequest {
    private String id;
    private String customerId;
    private String vehicleId;
    private LocalDate startDate;
    private LocalDate expectedReturnDate;
    private double dailyPrice;
    private RentalRequestStatus status;
    private String employeeId;
    private LocalDateTime createdAt;

    public RentalRequest() {
    }

    public RentalRequest(String id, String customerId, String vehicleId, LocalDate startDate, LocalDate expectedReturnDate, double dailyPrice, RentalRequestStatus status, String employeeId, LocalDateTime createdAt) {
        this.id = id;
        this.customerId = customerId;
        this.vehicleId = vehicleId;
        this.startDate = startDate;
        this.expectedReturnDate = expectedReturnDate;
        this.dailyPrice = dailyPrice;
        this.status = status;
        this.employeeId = employeeId;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(String vehicleId) {
        this.vehicleId = vehicleId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getExpectedReturnDate() {
        return expectedReturnDate;
    }

    public void setExpectedReturnDate(LocalDate expectedReturnDate) {
        this.expectedReturnDate = expectedReturnDate;
    }

    public double getDailyPrice() {
        return dailyPrice;
    }

    public void setDailyPrice(double dailyPrice) {
        this.dailyPrice = dailyPrice;
    }

    public RentalRequestStatus getStatus() {
        return status;
    }

    public void setStatus(RentalRequestStatus status) {
        this.status = status;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
