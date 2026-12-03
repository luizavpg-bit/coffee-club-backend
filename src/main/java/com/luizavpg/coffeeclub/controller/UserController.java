
package com.luizavpg.coffeeclub.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.luizavpg.coffeeclub.model.User;
import com.luizavpg.coffeeclub.model.UserLogin;
import com.luizavpg.coffeeclub.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/usuarios")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/all")
    public ResponseEntity<List<User>> getAll() {
        return ResponseEntity.ok(userService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getById(@PathVariable Long id) {
        return userService.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/cadastrar")
    public ResponseEntity<User> registerUser(
            @Valid @RequestBody User user) {

        return userService.registerUser(user)
                .map(savedUser -> ResponseEntity
                        .status(HttpStatus.CREATED)
                        .body(savedUser))
                .orElse(ResponseEntity.badRequest().build());
    }

    @PutMapping("/atualizar")
    public ResponseEntity<User> updateUser(
            @Valid @RequestBody User user) {

        return userService.updateUser(user)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/logar")
    public ResponseEntity<UserLogin> authenticateUser(
            @RequestBody UserLogin login) {

        return userService.authenticateUser(login)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .build());
    }
}
