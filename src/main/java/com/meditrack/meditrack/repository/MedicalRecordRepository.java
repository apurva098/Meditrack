
package com.meditrack.meditrack.repository;

import com.meditrack.meditrack.model.MedicalRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MedicalRecordRepository
        extends JpaRepository<MedicalRecord, Integer> {

    List<MedicalRecord> findAllByOrderByRecordDateDesc();
}

