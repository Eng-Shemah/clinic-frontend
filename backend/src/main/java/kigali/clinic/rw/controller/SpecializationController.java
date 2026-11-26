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
import org.springframework.web.bind.annotation.RestController;

import kigali.clinic.rw.domain.Specialization;
import kigali.clinic.rw.service.SpecializationService;

@RestController
@RequestMapping({"/api/specializations", "/api/specialization"})
public class SpecializationController {

    @Autowired
    private SpecializationService specializationServ;

    @PostMapping({"", "/save"})
    public ResponseEntity<Specialization> saveSpecialization(@RequestBody Specialization specialization) {
        return new ResponseEntity<>(specializationServ.saveSpecialization(specialization), HttpStatus.CREATED);
    }

    @GetMapping
    public List<Specialization> getAllSpecializations() {
        return specializationServ.getAllSpecializations();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Specialization> getSpecialization(@PathVariable UUID id) {
        Optional<Specialization> specialization = specializationServ.getSpecialization(id);
        return specialization.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Specialization> updateSpecialization(@PathVariable UUID id, @RequestBody Specialization specialization) {
        Optional<Specialization> updated = specializationServ.updateSpecialization(id, specialization);
        return updated.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSpecialization(@PathVariable UUID id) {
        if (specializationServ.deleteSpecialization(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/unused")
    public List<Specialization> getUnusedSpecializations() {
        return specializationServ.findUnusedSpecializations();
    }
}
