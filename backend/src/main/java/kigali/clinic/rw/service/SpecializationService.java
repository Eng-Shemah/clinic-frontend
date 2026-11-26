package kigali.clinic.rw.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import kigali.clinic.rw.domain.Specialization;
import kigali.clinic.rw.repository.SpecializationRepository;

@Service
public class SpecializationService {

    @Autowired
    private SpecializationRepository specializationRepo;

    public Specialization saveSpecialization(Specialization specialization) {
        return specializationRepo.save(specialization);
    }

    public List<Specialization> getAllSpecializations() {
        return specializationRepo.findAll();
    }

    public Optional<Specialization> getSpecialization(UUID id) {
        return specializationRepo.findById(id);
    }

    public Optional<Specialization> updateSpecialization(UUID id, Specialization specialization) {
        return specializationRepo.findById(id).map(existing -> {
            existing.setName(specialization.getName());
            return specializationRepo.save(existing);
        });
    }

    public boolean deleteSpecialization(UUID id) {
        if (!specializationRepo.existsById(id)) {
            return false;
        }
        specializationRepo.deleteById(id);
        return true;
    }

    public List<Specialization> findUnusedSpecializations() {
        return specializationRepo.findUnusedSpecializations();
    }
}
