package com.userconnect.backend.controller;

import com.userconnect.backend.model.User;
import com.userconnect.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController // Marks this class as a REST controller
@RequestMapping("/api/users") // Base path for all endpoints in this controller
@CrossOrigin(origins = "*") // IMPORTANT for frontend. Allows requests from any origin (e.g., your Android app). For production, replace "*" with your specific frontend URL(s).
public class UserController {

    @Autowired // Injects the UserRepository dependency
    private UserRepository userRepository;

    /**
     * GET /api/users
     * Retrieves all users from the database.
     * @return A list of User objects.
     */
    @GetMapping
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * GET /api/users/{id}
     * Retrieves a single user by their ID.
     * @param id The ID of the user to retrieve.
     * @return ResponseEntity with the User object if found, or HttpStatus.NOT_FOUND.
     */
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        Optional<User> user = userRepository.findById(id);
        return user.map(value -> new ResponseEntity<>(value, HttpStatus.OK))
                    .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    /**
     * POST /api/users
     * Adds a new user to the database.
     * @param user The User object to be created (sent in the request body).
     * @return ResponseEntity with the created User object and HttpStatus.CREATED.
     */
    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody User user) {
        User savedUser = userRepository.save(user);
        return new ResponseEntity<>(savedUser, HttpStatus.CREATED);
    }

    /**
     * PUT /api/users/{id}
     * Updates an existing user in the database.
     * @param id The ID of the user to update.
     * @param userDetails The updated User object (sent in the request body).
     * @return ResponseEntity with the updated User object if found, or HttpStatus.NOT_FOUND.
     */
    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @RequestBody User userDetails) {
        Optional<User> userOptional = userRepository.findById(id);

        if (userOptional.isPresent()) {
            User existingUser = userOptional.get();
            // Update fields from userDetails
            existingUser.setName(userDetails.getName());
            existingUser.setEmail(userDetails.getEmail());
            existingUser.setPhone(userDetails.getPhone());

            User updatedUser = userRepository.save(existingUser);
            return new ResponseEntity<>(updatedUser, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * DELETE /api/users/{id}
     * Deletes a user from the database.
     * @param id The ID of the user to delete.
     * @return ResponseEntity with HttpStatus.NO_CONTENT on successful deletion, or HttpStatus.INTERNAL_SERVER_ERROR if an error occurs.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteUser(@PathVariable Long id) {
        try {
            userRepository.deleteById(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT); // 204 No Content
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR); // 500 Internal Server Error
        }
    }
}