package kigali.clinic.rw.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.repository.AppointmentRepository;
import kigali.clinic.rw.repository.PrescriptionRepository;

@Service
public class AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepo;

    @Autowired
    private PrescriptionRepository prescriptionRepo;

    public String saveAppointment(Appointment appointment) {
        if (appointment.getAppointmentDate().isBefore(LocalDate.now())) {
            return "Appointment date cannot be in the past";
        }
        if (appointment.getDoctor() != null && appointment.getDoctor().getId() != null) {
            if (isDoctorBookedOnDate(appointment.getDoctor().getId(), appointment.getAppointmentDate())) {
                return "Doctor is already booked on that date";
            }
        }
        appointment.setStatus(AppointmentStatus.SCHEDULED);
        appointmentRepo.save(appointment);
        return "Appointment saved successfully";
    }

    public List<Appointment> getAllAppointments() {
        return appointmentRepo.findAll();
    }

    public Optional<Appointment> getAppointment(UUID id) {
        return appointmentRepo.findById(id);
    }

    public Optional<Appointment> updateAppointment(UUID id, Appointment appointment) {
        return appointmentRepo.findById(id).map(existing -> {
            existing.setAppointmentDate(appointment.getAppointmentDate());
            existing.setReason(appointment.getReason());
            existing.setDoctor(appointment.getDoctor());
            existing.setPatient(appointment.getPatient());
            return appointmentRepo.save(existing);
        });
    }

    public String updateStatus(UUID id, AppointmentStatus newStatus) {
        Optional<Appointment> opt = appointmentRepo.findById(id);
        if (!opt.isPresent()) {
            return "The appointment with that id does not exist";
        }
        Appointment appointment = opt.get();
        AppointmentStatus current = appointment.getStatus();
        boolean allowed = false;
        if (current == AppointmentStatus.SCHEDULED) {
            allowed = newStatus == AppointmentStatus.CONFIRMED || newStatus == AppointmentStatus.CANCELLED;
        } else if (current == AppointmentStatus.CONFIRMED) {
            allowed = newStatus == AppointmentStatus.COMPLETED || newStatus == AppointmentStatus.CANCELLED;
        }
        if (!allowed) {
            return "Cannot change status from " + current + " to " + newStatus;
        }
        appointment.setStatus(newStatus);
        appointmentRepo.save(appointment);
        return "Appointment status updated successfully";
    }

    public String rescheduleAppointment(UUID id, LocalDate newDate) {
        Optional<Appointment> opt = appointmentRepo.findById(id);
        if (!opt.isPresent()) {
            return "The appointment with that id does not exist";
        }
        Appointment appointment = opt.get();
        if (appointment.getStatus() == AppointmentStatus.COMPLETED || appointment.getStatus() == AppointmentStatus.CANCELLED) {
            return "A " + appointment.getStatus() + " appointment cannot be rescheduled";
        }
        if (newDate.isBefore(LocalDate.now())) {
            return "Appointment date cannot be in the past";
        }
        if (isDoctorBookedOnDate(appointment.getDoctor().getId(), newDate)) {
            return "Doctor is already booked on that date";
        }
        appointment.setAppointmentDate(newDate);
        appointment.setStatus(AppointmentStatus.SCHEDULED);
        appointmentRepo.save(appointment);
        return "Appointment rescheduled successfully";
    }

    public String deleteAppointment(UUID id) {
        Optional<Appointment> opt = appointmentRepo.findById(id);
        if (!opt.isPresent()) {
            return "The appointment with that id does not exist";
        }
        Appointment appointment = opt.get();
        if (prescriptionRepo.existsByAppointment(appointment)) {
            return "That appointment has prescriptions, delete them first";
        }
        appointmentRepo.deleteById(id);
        return "Appointment deleted successfully";
    }

    public boolean isDoctorBookedOnDate(UUID doctorId, LocalDate date) {
        return appointmentRepo.existsByDoctorIdAndAppointmentDateAndStatusNot(doctorId, date, AppointmentStatus.CANCELLED);
    }

    public List<Appointment> getAppointmentsByStatus(AppointmentStatus status) {
        return appointmentRepo.findByStatusOrderByAppointmentDateAsc(status);
    }

    public List<Appointment> getAppointmentsBetween(LocalDate start, LocalDate end) {
        return appointmentRepo.findByAppointmentDateBetweenOrderByAppointmentDateAsc(start, end);
    }

    public List<Object[]> getStatsByStatus() {
        return appointmentRepo.countAppointmentsByStatus();
    }

    @Transactional
    public int cancelDoctorDay(UUID doctorId, LocalDate date) {
        return appointmentRepo.cancelAppointmentsForDoctorOnDate(doctorId, date);
    }

    public Page<Appointment> getAppointmentsPage(Pageable pageable) {
        return appointmentRepo.findAll(pageable);
    }

    @Transactional
    public int deleteCancelledBefore(LocalDate date) {
        return appointmentRepo.deleteCancelledAppointmentsBefore(date);
    }

    public List<Appointment> getDoctorAgenda(UUID doctorId, LocalDate date) {
        return appointmentRepo.findByDoctorIdAndAppointmentDateAndStatusNot(doctorId, date, AppointmentStatus.CANCELLED);
    }

    public List<Appointment> getUpcomingForPatient(String ssNumber) {
        List<AppointmentStatus> statuses = List.of(AppointmentStatus.SCHEDULED, AppointmentStatus.CONFIRMED);
        return appointmentRepo.findByPatientSsNumberAndAppointmentDateGreaterThanEqualAndStatusInOrderByAppointmentDateAsc(ssNumber, LocalDate.now(), statuses);
    }

    public long countAppointmentsToday() {
        return appointmentRepo.countByAppointmentDate(LocalDate.now());
    }

    public long countByStatus(AppointmentStatus status) {
        return appointmentRepo.countByStatus(status);
    }
}
