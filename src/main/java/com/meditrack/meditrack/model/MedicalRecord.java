
package com.meditrack.meditrack.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "medical_records")
public class MedicalRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String title;
    private String recordType;
    private LocalDate recordDate;

    @Column(length = 3000)
    private String notes;

    public MedicalRecord() {
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getRecordType() {
        return recordType;
    }

    public LocalDate getRecordDate() {
        return recordDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setRecordType(String recordType) {
        this.recordType = recordType;
    }

    public void setRecordDate(LocalDate recordDate) {
        this.recordDate = recordDate;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
