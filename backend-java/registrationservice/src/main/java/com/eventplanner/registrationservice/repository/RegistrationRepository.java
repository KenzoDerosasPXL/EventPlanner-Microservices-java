package com.eventplanner.registrationservice.repository;

import com.eventplanner.registrationservice.domain.Registration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RegistrationRepository extends JpaRepository<Registration, Long> {

    long countByEventIdAndCanceledFalse(Long eventId);

    boolean existsByEmailAndEventIdAndCanceledFalse(String email, Long eventId);

    Optional<Registration> findByEventIdAndEmailIgnoreCaseAndCanceledFalse(Long eventId, String email);
}
