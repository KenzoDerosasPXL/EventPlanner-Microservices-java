package com.eventplanner.registrationservice.repository;

import com.eventplanner.registrationservice.domain.Registration;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RegistrationRepository extends JpaRepository<Registration, Long> {

    long countByEventIdAndCanceledFalse(Long eventId);

    boolean existsByEmailAndEventIdAndCanceledFalse(String email, Long eventId);

    Optional<Registration> findByEventIdAndEmailIgnoreCaseAndCanceledFalse(Long eventId, String email);

    Page<Registration> findByEventIdAndCanceledFalseOrderByRegisteredAtDesc(Long eventId, Pageable pageable);

    List<Registration> findByEventIdAndCanceledFalse(Long eventId);
}
