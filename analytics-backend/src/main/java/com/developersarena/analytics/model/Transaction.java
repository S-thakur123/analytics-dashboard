package com.developersarena.analytics.model;


import java.io.Serializable;

// Serializable is required for RabbitMQ to "package" the object
public class Transaction extends AnalyticsEvent implements Serializable {
    private String id;
    private String userId;
    private Double value;

    // Default constructor for Jackson (JSON Parser)
    public Transaction() {
        super();
    }

    public Transaction(String id, String userId, Double value) {
        this.id = id;
        this.userId = userId;
        this.value = value;
    }

    // Standard Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public Double getValue() { return value; }
    public void setValue(Double value) { this.value = value; }

}
