
package com.meditrack.meditrack.controller;

import com.meditrack.meditrack.model.*;
import com.meditrack.meditrack.repository.AppointmentRepository;
import com.meditrack.meditrack.repository.MedicalRecordRepository;
import com.meditrack.meditrack.repository.MedicineIntakeRepository;
import com.meditrack.meditrack.service.MedicineService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;

@Controller
public class MedicineController {

    private final MedicineService medicineService;
    private final AppointmentRepository appointmentRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final MedicineIntakeRepository intakeRepository;

    public MedicineController(
            MedicineService medicineService,
            AppointmentRepository appointmentRepository,
            MedicalRecordRepository medicalRecordRepository,
            MedicineIntakeRepository intakeRepository) {

        this.medicineService = medicineService;
        this.appointmentRepository = appointmentRepository;
        this.medicalRecordRepository = medicalRecordRepository;
        this.intakeRepository = intakeRepository;
    }

    @GetMapping("/")
    public String home(
            @RequestParam(required = false, defaultValue = "") String q,
            Model model) {

        List<Medicine> all = medicineService.getAllMedicines();

        String search = q.trim().toLowerCase();

        List<Medicine> visible = all.stream()
                .filter(m -> m.getName() != null
                        && m.getName().toLowerCase().contains(search))
                .collect(Collectors.toList());

        model.addAttribute("medicines", visible);
        model.addAttribute("searchQuery", q);
        model.addAttribute("totalMedicines", all.size());

        model.addAttribute("takenMedicines",
                all.stream().filter(Medicine::isTaken).count());

        model.addAttribute("pendingMedicines",
                all.stream().filter(m -> !m.isTaken()).count());

        model.addAttribute("lowStockCount",
                all.stream().filter(m ->
                        m.getStockQuantity() <= m.getLowStockThreshold()).count());

        model.addAttribute("upcomingAppointments",
                appointmentRepository
                        .findAllByOrderByAppointmentDateAscAppointmentTimeAsc()
                        .stream()
                        .filter(a -> a.getAppointmentDate() != null
                                && !a.getAppointmentDate().isBefore(LocalDate.now())
                                && !a.getAppointmentDate().isAfter(LocalDate.now().plusDays(7)))
                        .count());

        return "index";
    }

    @GetMapping("/add")
    public String showAddForm() {
        return "add-medicine";
    }

    @PostMapping("/add")
    public String addMedicine(@ModelAttribute Medicine medicine) {
        medicineService.addMedicine(medicine);
        return "redirect:/";
    }

    @PostMapping("/taken/{id}")
    public String markAsTaken(@PathVariable int id) {
        medicineService.markAsTaken(id);
        return "redirect:/";
    }

    @PostMapping("/delete/{id}")
    public String deleteMedicine(@PathVariable int id) {
        medicineService.deleteMedicine(id);
        return "redirect:/";
    }

    @GetMapping("/history")
    public String history(Model model) {
        model.addAttribute("medicines", medicineService.getAllMedicines());
        return "history";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable int id, Model model) {
        Medicine medicine = medicineService.getMedicineById(id);

        if (medicine == null) {
            return "redirect:/";
        }

        model.addAttribute("medicine", medicine);
        return "edit-medicine";
    }

    @PostMapping("/edit/{id}")
    public String updateMedicine(
            @PathVariable int id,
            @ModelAttribute Medicine medicine) {

        medicineService.updateMedicine(id, medicine);
        return "redirect:/";
    }

    @GetMapping("/tracker/{id}")
    public String showTracker(@PathVariable int id, Model model) {
        Medicine medicine = medicineService.getMedicineById(id);

        if (medicine == null) {
            return "redirect:/";
        }

        List<MedicineIntake> intakes = medicineService.getMedicineIntakes(id);

        long taken = intakes.stream()
                .filter(MedicineIntake::isTaken)
                .count();

        model.addAttribute("medicine", medicine);
        model.addAttribute("intakes", intakes);
        model.addAttribute("takenCount", taken);
        model.addAttribute("totalCount", intakes.size());
        model.addAttribute("progressPercent",
                intakes.isEmpty() ? 0 : taken * 100 / intakes.size());

        return "tracker";
    }

    @PostMapping("/intake/taken/{intakeId}")
    public String markIntakeAsTaken(
            @PathVariable int intakeId,
            @RequestParam int medicineId) {

        medicineService.markIntakeAsTaken(intakeId);
        return "redirect:/tracker/" + medicineId;
    }

    @PostMapping("/stock/{id}")
    public String updateStock(
            @PathVariable int id,
            @RequestParam int stockQuantity) {

        medicineService.updateStock(id, stockQuantity);
        return "redirect:/";
    }

    @GetMapping("/appointments")
    public String appointments(Model model) {
        model.addAttribute("appointments",
                appointmentRepository
                        .findAllByOrderByAppointmentDateAscAppointmentTimeAsc());

        model.addAttribute("appointment", new Appointment());

        return "appointments";
    }

    @PostMapping("/appointments")
    public String addAppointment(@ModelAttribute Appointment appointment) {
        if (appointment.getAppointmentDate() != null
                && appointment.getAppointmentDate().isBefore(LocalDate.now())) {
            return "redirect:/appointments?error=past";
        }

        appointmentRepository.save(appointment);
        return "redirect:/appointments";
    }

    @PostMapping("/appointments/delete/{id}")
    public String deleteAppointment(@PathVariable int id) {
        appointmentRepository.deleteById(id);
        return "redirect:/appointments";
    }

    @GetMapping("/records")
    public String records(Model model) {
        model.addAttribute("records",
                medicalRecordRepository.findAllByOrderByRecordDateDesc());

        model.addAttribute("record", new MedicalRecord());

        return "records";
    }

    @PostMapping("/records")
    public String addRecord(@ModelAttribute MedicalRecord record) {
        medicalRecordRepository.save(record);
        return "redirect:/records";
    }

    @PostMapping("/records/delete/{id}")
    public String deleteRecord(@PathVariable int id) {
        medicalRecordRepository.deleteById(id);
        return "redirect:/records";
    }

    @GetMapping("/notifications")
    public String notifications(Model model) {
        List<String> alerts = new ArrayList<>();

        for (Medicine medicine : medicineService.getAllMedicines()) {
            if (medicine.getStockQuantity() <= medicine.getLowStockThreshold()) {
                alerts.add("Low stock: " + medicine.getName()
                        + " has " + medicine.getStockQuantity()
                        + " unit(s) remaining.");
            }
        }

        for (Appointment appointment :
                appointmentRepository
                        .findAllByOrderByAppointmentDateAscAppointmentTimeAsc()) {

            if (appointment.getAppointmentDate() != null
                    && !appointment.getAppointmentDate().isBefore(LocalDate.now())
                    && !appointment.getAppointmentDate().isAfter(LocalDate.now().plusDays(7))) {

                alerts.add("Upcoming appointment with "
                        + appointment.getDoctorName()
                        + " on " + appointment.getAppointmentDate() + ".");
            }
        }

        for (MedicineIntake intake : intakeRepository.findAll()) {
            if (!intake.isTaken()
                    && intake.getIntakeDate().isBefore(LocalDate.now())) {

                alerts.add("Past unmarked tracking entry: "
                        + intake.getMedicine().getName()
                        + " for " + intake.getIntakeDate() + ".");
            }
        }

        model.addAttribute("alerts", alerts);
        return "notifications";
    }
}
