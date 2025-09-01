package com.afya.models;

public class SupplyUsage {
    private int usageId;
    private int supplyId;
    private String userType;
    private int userId;
    private int quantityUsed;
    private String usageDate;

    public SupplyUsage(int usageId, int supplyId, String userType, int userId, int quantityUsed, String usageDate) {
        this.usageId = usageId;
        this.supplyId = supplyId;
        this.userType = userType;
        this.userId = userId;
        this.quantityUsed = quantityUsed;
        this.usageDate = usageDate;
    }

    public int getUsageId() {
        return usageId;
    }

    public void setUsageId(int usageId) {
        this.usageId = usageId;
    }

    public int getSupplyId() {
        return supplyId;
    }

    public void setSupplyId(int supplyId) {
        this.supplyId = supplyId;
    }

    public String getUserType() {
        return userType;
    }

    public void setUserType(String userType) {
        this.userType = userType;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getQuantityUsed() {
        return quantityUsed;
    }

    public void setQuantityUsed(int quantityUsed) {
        this.quantityUsed = quantityUsed;
    }

    public String getUsageDate() {
        return usageDate;
    }

    public void setUsageDate(String usageDate) {
        this.usageDate = usageDate;
    }
}