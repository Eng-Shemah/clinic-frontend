package kigali.clinic.rw.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.domain.Office;
import kigali.clinic.rw.repository.DoctorRepository;
import kigali.clinic.rw.repository.OfficeRepository;

@Service
public class OfficeService {

    @Autowired
    private OfficeRepository officeRepo;

    @Autowired
    private DoctorRepository doctorRepo;

    public Office saveOffice(Office office) {
        return officeRepo.save(office);
    }

    public List<Office> getAllOffices() {
        return officeRepo.findAll();
    }

    public Optional<Office> getOffice(UUID id) {
        return officeRepo.findById(id);
    }

    public Optional<Office> updateOffice(UUID id, Office office) {
        return officeRepo.findById(id).map(existingOffice -> {
            existingOffice.setName(office.getName());
            existingOffice.setOfficeNumber(office.getOfficeNumber());
            return officeRepo.save(existingOffice);
        });
    }

    public boolean deleteOffice(UUID id) {
        if (!officeRepo.existsById(id)) {
            return false;
        }
        unassignDoctor(id);
        officeRepo.deleteById(id);
        return true;
    }


    public String deleteOfficeByNumber(int officeNumber) {
        Office existing = officeRepo.findByOfficeNumber(officeNumber);
        if (existing == null) {
            return "Office not found";
        }
        unassignDoctor(existing.getId());
        officeRepo.delete(existing);
        return "Office deleted successfully";
    }

    private void unassignDoctor(UUID officeId) {
        Doctor assignedDoctor = doctorRepo.findByOffice_Id(officeId);
        if (assignedDoctor != null) {
            assignedDoctor.setOffice(null);
            doctorRepo.save(assignedDoctor);
        }
    }

    public boolean officeNumberExists(int officeNumber) {
        return officeRepo.findByOfficeNumber(officeNumber) != null;
    }

    public List<Object[]> findBusiestOffice() {
        return officeRepo.findBusiestOffice();
    }

    public List<Office> findFreeOffices() {
        return officeRepo.findFreeOffices();
    }
}
