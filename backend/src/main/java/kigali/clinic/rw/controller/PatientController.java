package kigali.clinic.rw.controller;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import kigali.clinic.rw.domain.Patient;
import kigali.clinic.rw.service.AppointmentService;
import kigali.clinic.rw.service.DoctorService;
import kigali.clinic.rw.service.PatientService;

@RestController
@RequestMapping({"/api/patients", "/api/patient"})
public class PatientController {

    @Autowired
    private PatientService patientServ;

    @Autowired
    private DoctorService doctorServ;

    @Autowired
    private AppointmentService appointmentServ;

    @PostMapping({"", "/save"})
    public ResponseEntity<Patient> savePatient(@RequestBody Patient patient) {
        return ResponseEntity.status(HttpStatus.CREATED).body(patientServ.savePatient(patient));
    }

    @GetMapping
    public List<Patient> getAllPatients() {
        return patientServ.getAllPatients();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Patient> getPatient(@PathVariable UUID id) {
        Optional<Patient> patient = patientServ.getPatient(id);
        return patient.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Patient> updatePatient(@PathVariable UUID id, @RequestBody Patient patient) {
        Optional<Patient> updatedPatient = patientServ.updatePatient(id, patient);
        return updatedPatient.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePatient(@PathVariable UUID id) {
        if (patientServ.deletePatient(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/by-last-name")
    public List<Patient> getPatientsByLastName(@RequestParam String lastName) {
        return patientServ.findPatientsByLastName(lastName);
    }

    @GetMapping("/of-doctor/{doctorId}")
    public ResponseEntity<?> getPatientsOfDoctor(@PathVariable UUID doctorId) {
        if (!doctorServ.getDoctor(doctorId).isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("The doctor with that id does not exist");
        }
        return ResponseEntity.ok(patientServ.findPatientsOfDoctor(doctorId));
    }

    @GetMapping("/frequent")
    public List<Patient> getFrequentPatients(@RequestParam(defaultValue = "3") long min) {
        return patientServ.findFrequentPatients(min);
    }

    @GetMapping("/{ssNumber}/upcoming")
    public ResponseEntity<?> getUpcomingAppointments(@PathVariable String ssNumber) {
        if (patientServ.findBySsNumber(ssNumber) == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("That patient with that ssnumber does not exist");
        }
        return ResponseEntity.ok(appointmentServ.getUpcomingForPatient(ssNumber));
    }
}
