package com.example.crud_vaadin;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerRestController {

    private final CustomerRepository repository;

    public CustomerRestController(CustomerRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/statistics")
public java.util.Map<String, Object> statistics() {
    return java.util.Map.of(
            "totalCustomers", repository.count(),
            "contributorStudentId", "THEIR_STUDENT_ID");
}

    @GetMapping
    public List<Customer> getAll(@RequestParam(required = false) String name) {
        if (name == null || name.isBlank()) {
            return repository.findAll();
        }
        return repository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(name, name);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Customer> getById(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Customer> create(@RequestBody Customer body) {
        if (isInvalid(body)) return ResponseEntity.badRequest().build();
        Customer saved = repository.save(
                new Customer(body.getFirstName(), body.getLastName(), body.getEmail()));
        return ResponseEntity.created(URI.create("/api/customers/" + saved.getId())).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Customer> update(@PathVariable Long id, @RequestBody Customer body) {
        if (isInvalid(body)) return ResponseEntity.badRequest().build();
        return repository.findById(id).map(existing -> {
            existing.setFirstName(body.getFirstName());
            existing.setLastName(body.getLastName());
            existing.setEmail(body.getEmail());
            return ResponseEntity.ok(repository.save(existing));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repository.existsById(id)) return ResponseEntity.notFound().build();
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private boolean isInvalid(Customer c) {
        return c == null
                || c.getFirstName() == null || c.getFirstName().isBlank()
                || c.getLastName() == null || c.getLastName().isBlank();
    }
}