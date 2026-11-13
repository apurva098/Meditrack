package com.meditrack.meditrack.model;

import jakarta.persistence.*;

@Entity
@Table(name = "medicines")
public class Medicine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String name;
    private String dosage;
    private String startDate;
    private String endDate;
    private String reminderTime;
    private boolean taken;

    private int stockQuantity = 0;
    private int lowStockThreshold = 5;

    public Medicine() {
    }

    public Medicine(int id, String name, String dosage,
                    String startDate, String endDate,
                    String reminderTime) {
        this.id = id;
        this.name = name;
        this.dosage = dosage;
        this.startDate = startDate;
        this.endDate = endDate;
        this.reminderTime = reminderTime;
        this.taken = false;
        this.stockQuantity = 0;
        this.lowStockThreshold = 5;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getDosage() { return dosage; }
    public String getStartDate() { return startDate; }
    public String getEndDate() { return endDate; }
    public String getReminderTime() { return reminderTime; }
    public boolean isTaken() { return taken; }
    public int getStockQuantity() { return stockQuantity; }
    public int getLowStockThreshold() { return lowStockThreshold; }

    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setDosage(String dosage) { this.dosage = dosage; }
    public void setStartDate(String startDate) { this.startDate = startDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }
    public void setReminderTime(String reminderTime) { this.reminderTime = reminderTime; }
    public void setTaken(boolean taken) { this.taken = taken; }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = Math.max(0, stockQuantity);
    }

    public void setLowStockThreshold(int lowStockThreshold) {
        this.lowStockThreshold = Math.max(0, lowStockThreshold);
    }
}
