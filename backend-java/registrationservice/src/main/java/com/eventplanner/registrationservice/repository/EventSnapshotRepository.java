package com.eventplanner.registrationservice.repository;

import com.eventplanner.registrationservice.domain.EventSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventSnapshotRepository extends JpaRepository<EventSnapshot, Long> {
}
