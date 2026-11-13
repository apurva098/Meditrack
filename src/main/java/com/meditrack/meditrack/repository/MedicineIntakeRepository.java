package com.meditrack.meditrack.repository;

import com.meditrack.meditrack.model.Medicine;
import com.meditrack.meditrack.model.MedicineIntake;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface MedicineIntakeRepository
        extends JpaRepository<MedicineIntake, Integer> {

    List<MedicineIntake> findByMedicineOrderByIntakeDateAsc(
            Medicine medicine);

    List<MedicineIntake> findByMedicineAndIntakeDateBetweenOrderByIntakeDateAsc(
            Medicine medicine, LocalDate startDate, LocalDate endDate);

    boolean existsByMedicineAndIntakeDate(
            Medicine medicine, LocalDate intakeDate);
}
