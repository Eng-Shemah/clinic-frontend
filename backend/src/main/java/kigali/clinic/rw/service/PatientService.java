package kigali.clinic.rw.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import kigali.clinic.rw.domain.Patient;
import kigali.clinic.rw.repository.PatientRepository;

@Service
public class PatientService {

    @Autowired
    private PatientRepository patientRepo;

    public Patient savePatient(Patient patient) {
        return patientRepo.save(patient);
    }

    public List<Patient> getAllPatients() {
        return patientRepo.findAll();
    }

    public Optional<Patient> getPatient(UUID id) {
        return patientRepo.findById(id);
    }

    public Optional<Patient> updatePatient(UUID id, Patient patient) {
        return patientRepo.findById(id).map(existingPatient -> {
            existingPatient.setFirstName(patient.getFirstName());
            existingPatient.setLastName(patient.getLastName());
            existingPatient.setDateOfBirth(patient.getDateOfBirth());
            existingPatient.setSsNumber(patient.getSsNumber());
            return patientRepo.save(existingPatient);
        });
    }

    public boolean deletePatient(UUID id) {
        if (!patientRepo.existsById(id)) {
            return false;
        }
        patientRepo.deleteById(id);
        return true;
    }

    public List<Patient> findPatientsByLastName(String lastName) {
        return patientRepo.findByLastNameIgnoreCaseOrderByFirstNameAsc(lastName);
    }

    public List<Patient> findPatientsOfDoctor(UUID doctorId) {
        return patientRepo.findPatientsByDoctorId(doctorId);
    }

    public List<Patient> findFrequentPatients(long min) {
        return patientRepo.findFrequentPatients(min);
    }

    public Patient findBySsNumber(String ssNumber) {
        return patientRepo.findBySsNumber(ssNumber);
    }
}