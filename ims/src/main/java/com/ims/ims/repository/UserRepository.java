package com.ims.ims.repository;
 
import com.ims.ims.model.User;
import com.ims.ims.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;
 
/**
 * Repository for managing user data
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    /**
     * Find a user by username
     * SELECT * FROM users WHERE username = ?
     * 
     * @param username - login name
     * @return Optional containing the user
     */
    Optional<User> findByUsername(String username);
    
    /**
     * Find a user by email
     * SELECT * FROM users WHERE email = ?
     * 
     * @param email - email
     * @return Optional containing the user
     */
    Optional<User> findByEmail(String email);
    
    /**
     * Check whether a user with the given username exists
     * SELECT COUNT(*) FROM users WHERE username = ?
     */
    boolean existsByUsername(String username);
    
    /**
     * Check whether a user with the given email exists
     * SELECT COUNT(*) FROM users WHERE email = ?
     */
    boolean existsByEmail(String email);
    
    /**
     * Get all active users
     * SELECT * FROM users WHERE active = true
     * 
     * @return list of all active users
     */
    List<User> findByActiveTrue();
    
    /**
     * Get all inactive users
     * SELECT * FROM users WHERE active = false
     */
    List<User> findByActiveFalse();
    
    /**
     * Get all users with a given role
     * SELECT * FROM users WHERE role = ?
     * 
     * @param role - Role (ADMIN, MANAGER, STAFF)
     * @return list of users with the given role
     */
    List<User> findByRole(Role role);
    
    /**
     * Find users by their full name (case-insensitive)
     * SELECT * FROM users WHERE LOWER(full_name) LIKE LOWER(?)
     * 
     * @param fullName - part of the full name
     * @return list of matching users
     */
    List<User> findByFullNameContainingIgnoreCase(String fullName);

    // Add this line in UserRepository.java
    Optional<User> findByUsernameAndPassword(String username, String password);
}