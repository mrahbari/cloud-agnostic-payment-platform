package com.payment.identity.repository;

import com.payment.identity.domain.KycLevel;
import com.payment.identity.domain.User;
import com.payment.identity.domain.UserStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA repository for User.
 */
@Repository
public interface UserJpaRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM User u WHERE u.email = :email")
    Optional<User> findByEmailForUpdate(String email);

    @Lock(LockModeType.OPTIMISTIC)
    Optional<User> findByIdForUpdate(UUID id);

    Page<User> findByStatus(UserStatus status, Pageable pageable);

    Page<User> findByKycLevel(KycLevel kycLevel, Pageable pageable);
}
