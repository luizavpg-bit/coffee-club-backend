
package com.luizavpg.coffeeclub.service;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.luizavpg.coffeeclub.model.User;
import com.luizavpg.coffeeclub.model.UserLogin;
import com.luizavpg.coffeeclub.model.UserRole;
import com.luizavpg.coffeeclub.repository.UserRepository;
import com.luizavpg.coffeeclub.security.JwtService;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            JwtService jwtService,
            AuthenticationManager authenticationManager,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.passwordEncoder = passwordEncoder;
    }

    public List<User> getAll() {
        return userRepository.findAll();
    }

    public Optional<User> getById(Long id) {
        return userRepository.findById(id);
    }

    public Optional<User> registerUser(User user) {

        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            return Optional.empty();
        }

        user.setId(null);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(UserRole.CUSTOMER);
        user.setActive(true);

        return Optional.of(userRepository.save(user));
    }

    public Optional<User> updateUser(User user) {

        if (user.getId() == null) {
            return Optional.empty();
        }

        Optional<User> optionalExistingUser =
                userRepository.findById(user.getId());

        if (optionalExistingUser.isEmpty()) {
            return Optional.empty();
        }

        User existingUser = optionalExistingUser.get();

        Optional<User> userWithSameEmail =
                userRepository.findByEmail(user.getEmail());

        if (userWithSameEmail.isPresent()
                && !userWithSameEmail.get().getId().equals(user.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "E-mail já cadastrado.");
        }

        existingUser.setName(user.getName());
        existingUser.setEmail(user.getEmail());
        existingUser.setPhoto(user.getPhoto());

        if (user.getPassword() != null && !user.getPassword().isBlank()) {
            existingUser.setPassword(
                    passwordEncoder.encode(user.getPassword()));
        }

        return Optional.of(userRepository.save(existingUser));
    }

    public Optional<UserLogin> authenticateUser(UserLogin login) {

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            login.getEmail(),
                            login.getPassword()));

            return userRepository.findByEmail(login.getEmail())
                    .map(user -> buildLoginResponse(login, user));

        } catch (AuthenticationException exception) {
            return Optional.empty();
        }
    }

    private UserLogin buildLoginResponse(UserLogin login, User user) {

        login.setId(user.getId());
        login.setName(user.getName());
        login.setPhoto(user.getPhoto());
        login.setPassword(null);
        login.setToken("Bearer " + jwtService.generateToken(user.getEmail()));

        return login;
    }
}
