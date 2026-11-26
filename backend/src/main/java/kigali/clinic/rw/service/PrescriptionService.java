package kigali.clinic.rw.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.domain.Prescription;
import kigali.clinic.rw.repository.AppointmentRepository;
import kigali.clinic.rw.repository.PrescriptionRepository;

@Service
public class PrescriptionService {

    @Autowired
    private PrescriptionRepository prescriptionRepo;

    @Autowired
    private AppointmentRepository appointmentRepo;

    public String savePrescription(UUID appointmentId, Prescription prescription) {
        Optional<Appointment> opt = appointmentRepo.findById(appointmentId);
        if (!opt.isPresent()) {
            return "The appointment with that id does not exist";
        }
        Appointment appointment = opt.get();
        if (appointment.getStatus() != AppointmentStatus.COMPLETED) {
            return "Prescriptions are only for COMPLETED appointments";
        }
        prescription.setIssuedDate(LocalDate.now());
        prescription.setAppointment(appointment);
        prescriptionRepo.save(prescription);
        return "Prescription saved successfully";
    }

    public Optional<Appointment> getAppointment(UUID appointmentId) {
        return appointmentRepo.findById(appointmentId);
    }

    public List<Prescription> getPrescriptionsByAppointment(Appointment appointment) {
        return prescriptionRepo.findByAppointment(appointment);
    }

    public List<Prescription> getPatientHistory(String ssNumber) {
        return prescriptionRepo.findByPatientSSNumber(ssNumber);
    }

    public String updatePrescription(UUID id, Prescription prescription) {
        Optional<Prescription> opt = prescriptionRepo.findById(id);
        if (!opt.isPresent()) {
            return "The prescription with that id does not exist";
        }
        Prescription existing = opt.get();
        existing.setMedicineName(prescription.getMedicineName());
        existing.setDosage(prescription.getDosage());
        existing.setDurationDays(prescription.getDurationDays());
        prescriptionRepo.save(existing);
        return "Prescription updated successfully";
    }

    public String deletePrescription(UUID id) {
        if (!prescriptionRepo.existsById(id)) {
            return "The prescription with that id does not exist";
        }
        prescriptionRepo.deleteById(id);
        return "Prescription deleted successfully";
    }

    public List<Object[]> getTopMedicines() {
        return prescriptionRepo.findTopMedicines();
    }
}
