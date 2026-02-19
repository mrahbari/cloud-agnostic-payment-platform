package com.payment.identity.service;

import com.payment.common.exception.DuplicateTransactionException;
import com.payment.common.exception.ResourceNotFoundException;
import com.payment.identity.service.UserUseCase;
import com.payment.identity.repository.DomainEventPublisher;
import com.payment.identity.domain.KycLevel;
import com.payment.identity.domain.User;
import com.payment.identity.event.UserCreatedEvent;
import com.payment.identity.event.UserVerifiedEvent;
import com.payment.identity.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/**
 * User application service implementation.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserApplicationService implements UserUseCase {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final DomainEventPublisher domainEventPublisher;

    @Override
    public User registerUser(String email, String password, String firstName, String lastName, String phoneNumber) {
        log.info("Registering user with email: {}", email);

        if (userRepository.existsByEmail(email)) {
            throw new DuplicateTransactionException("User with email " + email + " already exists");
        }

        String encodedPassword = passwordEncoder.encode(password);
        
        User user = User.builder()
                .email(email)
                .passwordHash(encodedPassword)
                .firstName(firstName)
                .lastName(lastName)
                .phoneNumber(phoneNumber)
                .build();

        User savedUser = userRepository.save(user);

        UserCreatedEvent event = new UserCreatedEvent(
                savedUser.getId().toString(),
                savedUser.getEmail(),
                savedUser.getFirstName(),
                savedUser.getLastName()
        );

        domainEventPublisher.publish(event);
        log.info("Published UserCreatedEvent for user: {}", savedUser.getId());

        return savedUser;
    }

    @Override
    @Transactional(readOnly = true)
    public User authenticate(String email, String password) {
        log.info("Authenticating user with email: {}", email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", email));

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        return user;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> getUserById(UUID userId) {
        return userRepository.findById(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public User verifyKyc(UUID userId, KycLevel kycLevel, String verifiedBy) {
        log.info("Verifying KYC for user: {} with level: {}", userId, kycLevel);

        User user = userRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId.toString()));

        user.updateKycLevel(kycLevel, verifiedBy);
        User savedUser = userRepository.save(user);

        UserVerifiedEvent event = new UserVerifiedEvent(
                user.getId().toString(),
                kycLevel.name(),
                verifiedBy
        );

        domainEventPublisher.publish(event);
        log.info("Published UserVerifiedEvent for user: {}", user.getId());

        return savedUser;
    }

    @Override
    public User suspendUser(UUID userId, String reason) {
        log.info("Suspending user: {} with reason: {}", userId, reason);

        User user = userRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId.toString()));

        user.suspend(reason);
        return userRepository.save(user);
    }

    @Override
    public User activateUser(UUID userId) {
        log.info("Activating user: {}", userId);

        User user = userRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId.toString()));

        user.activate();
        return userRepository.save(user);
    }
}
