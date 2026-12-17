

// ================================================================================
// 4️⃣ USER SERVICE
// ================================================================================
 

package com.ims.ims.service;
 
import com.ims.ims.model.User;
import com.ims.ims.model.Role;
import com.ims.ims.repository.UserRepository;
import com.ims.ims.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;

//import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
 
/**
 * Service for managing users
 * 
 * Handles:
 * - Creating, updating and deleting users
 * - Encrypting passwords
 * - Managing roles and permissions
 */

@Service
@Transactional
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    /*
    @Autowired
    private PasswordEncoder passwordEncoder;
    */
    /**
     * Get all users
     */
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    /**
     * Get a user by ID
     */
    @Transactional(readOnly = true)
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
    }
    
    /**
     * Find a user by username
     */
    @Transactional(readOnly = true)
    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
    }
    
    /**
     * Get all active users
     */
    @Transactional(readOnly = true)
    public List<User> getActiveUsers() {
        return userRepository.findByActiveTrue();
    }
    
    /**
     * Get all inactive users
     */
    @Transactional(readOnly = true)
    public List<User> getInactiveUsers() {
        return userRepository.findByActiveFalse();
    }
    
    /**
     * Get all users with a given role
     */
    @Transactional(readOnly = true)
    public List<User> getUsersByRole(Role role) {
        return userRepository.findByRole(role);
    }
    
    /**
     * Create a new user
     */
    public User createUser(User user) {
        // Validate the required data
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            throw new IllegalArgumentException("Username is required");
        }
        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            throw new IllegalArgumentException("Password is required");
        }
        if (user.getFullName() == null || user.getFullName().trim().isEmpty()) {
            throw new IllegalArgumentException("Full name is required");
        }
        
        // Verify no user with the same name exists
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new IllegalArgumentException("A user with the same name already exists");
        }
        
        // Verify the email
        if (user.getEmail() != null && !user.getEmail().trim().isEmpty()) {
            if (userRepository.existsByEmail(user.getEmail())) {
                throw new IllegalArgumentException("Email is already in use");
            }
        }
        /* 
        // Encrypt the password
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        */
        // Set default values
        if (user.getRole() == null) {
            user.setRole(Role.STAFF);
        }
        user.setActive(true);
        
        return userRepository.save(user);
    }
    
    /**
     * Update a user
     */
    public User updateUser(Long id, User userDetails) {
        User user = getUserById(id);
        
        // Update personal data
        if (userDetails.getFullName() != null && !userDetails.getFullName().trim().isEmpty()) {
            user.setFullName(userDetails.getFullName());
        }
        
        if (userDetails.getEmail() != null && !userDetails.getEmail().trim().isEmpty()) {
            Optional<User> existing = userRepository.findByEmail(userDetails.getEmail());
            if (existing.isPresent() && !existing.get().getId().equals(id)) {
                throw new IllegalArgumentException("Email is already in use");
            }
            user.setEmail(userDetails.getEmail());
        }
        
        // Update the role
        if (userDetails.getRole() != null) {
            user.setRole(userDetails.getRole());
        }
        
        return userRepository.save(user);
    }
    
    /**
     * Change password
     */
    /* 
    public User changePassword(Long id, String oldPassword, String newPassword) {
        User user = getUserById(id);
        
        // Verify the old password
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new IllegalArgumentException("Old password is incorrect");
        }
        
        // Verify the new password is not empty
        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("New password is required");
        }
        
        // Encrypt and save the new password
        user.setPassword(passwordEncoder.encode(newPassword));
        
        return userRepository.save(user);
    }*/
    
    /**
     * Enable/disable a user
     */
    public User toggleUserStatus(Long id) {
        User user = getUserById(id);
        user.setActive(!user.isActive());
        return userRepository.save(user);
    }
    
    /**
     * Delete a user
     */
    public void deleteUser(Long id) {
        User user = getUserById(id);
        userRepository.delete(user);
    }
}
 
