package kigali.clinic.rw.controller;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import kigali.clinic.rw.domain.Office;
import kigali.clinic.rw.service.OfficeService;

@RestController
@RequestMapping({"/api/offices", "/api/office"})
@CrossOrigin("*")
public class OfficeController {

    @Autowired
    private OfficeService officeServ;

    @PostMapping({"", "/save"})
    public ResponseEntity<?> saveOffice(@RequestBody Office office) {
        if (officeServ.officeNumberExists(office.getOfficeNumber())) {
            return new ResponseEntity<>("Office number already exists", HttpStatus.CONFLICT);
        }
        return new ResponseEntity<>(officeServ.saveOffice(office), HttpStatus.CREATED);
    }


    @DeleteMapping("/delete/{officeNumber}")
    public ResponseEntity<String> deleteOfficeByNumber(@PathVariable int officeNumber) {
        String message = officeServ.deleteOfficeByNumber(officeNumber);
        if (message.equals("Office deleted successfully")) {
            return new ResponseEntity<>(message, HttpStatus.OK);
        }
        return new ResponseEntity<>(message, HttpStatus.NOT_FOUND);
    }

    @GetMapping
    public List<Office> getAllOffices() {
        return officeServ.getAllOffices();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Office> getOffice(@PathVariable UUID id) {
        Optional<Office> office = officeServ.getOffice(id);
        return office.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Office> updateOffice(@PathVariable UUID id, @RequestBody Office office) {
        Optional<Office> updatedOffice = officeServ.updateOffice(id, office);
        return updatedOffice.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOffice(@PathVariable UUID id) {
        if (officeServ.deleteOffice(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/busiest")
    public ResponseEntity<?> getBusiestOffice() {
        List<Object[]> results = officeServ.findBusiestOffice();
        if (results.isEmpty()) {
            return ResponseEntity.ok("No appointments yet");
        }
        return ResponseEntity.ok(results.get(0));
    }

    @GetMapping("/free")
    public List<Office> getFreeOffices() {
        return officeServ.findFreeOffices();
    }
}
