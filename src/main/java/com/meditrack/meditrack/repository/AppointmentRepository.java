package com.meditrack.meditrack.repository;

import com.meditrack.meditrack.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AppointmentRepository
        extends JpaRepository<Appointment, Integer> {

    List<Appointment> findAllByOrderByAppointmentDateAscAppointmentTimeAsc();
}
