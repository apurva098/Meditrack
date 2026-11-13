package com.meditrack.meditrack.repository;

import com.meditrack.meditrack.model.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicineRepository extends JpaRepository<Medicine, Integer> {

}

