package com.payment.identity.repository;

import com.payment.identity.domain.User;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for User aggregate.
 */
public interface UserRepository {
    
    User save(User user);
    
    Optional<User> findById(UUID id);
    
    Optional<User> findByIdForUpdate(UUID id);
    
    Optional<User> findByEmail(String email);
    
    Optional<User> findByEmailForUpdate(String email);
    
    boolean existsByEmail(String email);
    
    void delete(User user);
}
