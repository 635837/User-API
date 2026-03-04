package com.example.users_api.controller;

import com.example.users_api.model.User;
import com.example.users_api.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserRepository repo;

    public UserController(UserRepository repo) {
        this.repo = repo;
    }

    // GET all
    @GetMapping
    public List<User> getUsers() {
        return repo.findAll();
    }

    // GET by id  --> http://localhost:8080/users/2
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        return repo.findById(id)
                   .map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }

    // POST create
    @PostMapping
    public ResponseEntity<User> addUser(@RequestBody User user) {
        User saved = repo.save(user);
        return ResponseEntity.created(URI.create("/users/" + saved.getId())).body(saved);
    }

    // (Optional) PUT update by id
    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @RequestBody User incoming) {
        return repo.findById(id)
                .map(existing -> {
                    if (incoming.getName() != null) existing.setName(incoming.getName());
                    if (incoming.getEmail() != null) existing.setEmail(incoming.getEmail());
                    User updated = repo.save(existing);
                    return ResponseEntity.ok(updated);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // (Optional) DELETE by id
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        if (!repo.existsById(id)) return ResponseEntity.notFound().build();
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}