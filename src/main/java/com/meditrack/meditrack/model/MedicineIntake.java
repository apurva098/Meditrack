package com.meditrack.meditrack.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(
    name = "medicine_intakes",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {"medicine_id", "intake_date"}
        )
    }
)
public class MedicineIntake {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    @JoinColumn(name = "medicine_id", nullable = false)
    private Medicine medicine;

    @Column(name = "intake_date", nullable = false)
    private LocalDate intakeDate;

    private boolean taken = false;

    public MedicineIntake() {
    }

    public MedicineIntake(Medicine medicine, LocalDate intakeDate) {
        this.medicine = medicine;
        this.intakeDate = intakeDate;
        this.taken = false;
    }

    public int getId() {
        return id;
    }

    public Medicine getMedicine() {
        return medicine;
    }

    public LocalDate getIntakeDate() {
        return intakeDate;
    }

    public boolean isTaken() {
        return taken;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setMedicine(Medicine medicine) {
        this.medicine = medicine;
    }

    public void setIntakeDate(LocalDate intakeDate) {
        this.intakeDate = intakeDate;
    }

    public void setTaken(boolean taken) {
        this.taken = taken;
    }
}

