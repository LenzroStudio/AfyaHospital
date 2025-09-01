package com.afya.models;

public class Supply {
    private int supplyId;
    private String name;
    private String category;
    private int quantityAvailable;
    private String expiryDate;

    public Supply(int supplyId, String name, String category, int quantityAvailable, String expiryDate) {
        this.supplyId = supplyId;
        this.name = name;
        this.category = category;
        this.quantityAvailable = quantityAvailable;
        this.expiryDate = expiryDate;
    }

    // Getters and setters
    public int getSupplyId() {
        return supplyId;
    }

    public void setSupplyId(int supplyId) {
        this.supplyId = supplyId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getQuantityAvailable() {
        return quantityAvailable;
    }

    public void setQuantityAvailable(int quantityAvailable) {
        this.quantityAvailable = quantityAvailable;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(String expiryDate) {
        this.expiryDate = expiryDate;
    }
}