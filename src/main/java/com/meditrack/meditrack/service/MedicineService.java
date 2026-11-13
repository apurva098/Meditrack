
package com.meditrack.meditrack.service;

import com.meditrack.meditrack.model.Medicine;
import com.meditrack.meditrack.model.MedicineIntake;
import com.meditrack.meditrack.repository.MedicineRepository;
import com.meditrack.meditrack.repository.MedicineIntakeRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class MedicineService {

    private final MedicineRepository medicineRepository;
    private final MedicineIntakeRepository intakeRepository;

    public MedicineService(
            MedicineRepository medicineRepository,
            MedicineIntakeRepository intakeRepository) {

        this.medicineRepository = medicineRepository;
        this.intakeRepository = intakeRepository;
    }

    public Medicine addMedicine(Medicine medicine) {

        LocalDate start = LocalDate.parse(medicine.getStartDate());
        LocalDate end = LocalDate.parse(medicine.getEndDate());

        if (end.isBefore(start)) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date");
        }

        medicine.setTaken(false);

        Medicine savedMedicine = medicineRepository.save(medicine);

        createMissingIntakes(savedMedicine);

        return savedMedicine;
    }

    private void createMissingIntakes(Medicine medicine) {

        LocalDate start = LocalDate.parse(medicine.getStartDate());
        LocalDate end = LocalDate.parse(medicine.getEndDate());

        for (LocalDate date = start;
             !date.isAfter(end);
             date = date.plusDays(1)) {

            boolean exists =
                    intakeRepository.existsByMedicineAndIntakeDate(
                            medicine, date);

            if (!exists) {
                MedicineIntake intake =
                        new MedicineIntake(medicine, date);

                intakeRepository.save(intake);
            }
        }
    }

    public List<Medicine> getAllMedicines() {
        return medicineRepository.findAll();
    }

    public Medicine getMedicineById(int id) {
        return medicineRepository.findById(id).orElse(null);
    }

    @Transactional
    public void deleteMedicine(int id) {

        Medicine medicine = getMedicineById(id);

        if (medicine != null) {

            List<MedicineIntake> intakes =
                    intakeRepository
                            .findByMedicineOrderByIntakeDateAsc(medicine);

            intakeRepository.deleteAll(intakes);
            medicineRepository.delete(medicine);
        }
    }

    public List<MedicineIntake> getMedicineIntakes(int medicineId) {

        Medicine medicine = getMedicineById(medicineId);

        if (medicine == null) {
            return List.of();
        }

        createMissingIntakes(medicine);

        return intakeRepository
                .findByMedicineOrderByIntakeDateAsc(medicine);
    }

    public void markIntakeAsTaken(int intakeId) {

        MedicineIntake intake =
                intakeRepository.findById(intakeId).orElse(null);

        if (intake != null) {
            intake.setTaken(true);
            intakeRepository.save(intake);
        }
    }

    @Transactional
    public void updateMedicine(int id, Medicine updatedMedicine) {

        Medicine medicine = getMedicineById(id);

        if (medicine != null) {

            LocalDate start =
                    LocalDate.parse(updatedMedicine.getStartDate());

            LocalDate end =
                    LocalDate.parse(updatedMedicine.getEndDate());

            if (end.isBefore(start)) {
                throw new IllegalArgumentException(
                        "End date cannot be before start date");
            }

            medicine.setName(updatedMedicine.getName());
            medicine.setDosage(updatedMedicine.getDosage());
            medicine.setStartDate(updatedMedicine.getStartDate());
            medicine.setEndDate(updatedMedicine.getEndDate());
            medicine.setReminderTime(updatedMedicine.getReminderTime());

            medicine.setStockQuantity(
                    updatedMedicine.getStockQuantity());

            medicine.setLowStockThreshold(
                    updatedMedicine.getLowStockThreshold());

            medicineRepository.save(medicine);

            createMissingIntakes(medicine);
        }
    }

    public void updateStock(int id, int quantity) {

        Medicine medicine = getMedicineById(id);

        if (medicine != null) {
            medicine.setStockQuantity(quantity);
            medicineRepository.save(medicine);
        }
    }

    public void markAsTaken(int id) {

        Medicine medicine = getMedicineById(id);

        if (medicine != null) {
            medicine.setTaken(true);
            medicineRepository.save(medicine);
        }
    }
}
