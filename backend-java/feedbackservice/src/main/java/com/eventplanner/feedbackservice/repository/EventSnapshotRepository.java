package com.eventplanner.feedbackservice.repository;

import com.eventplanner.feedbackservice.domain.EventSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventSnapshotRepository extends JpaRepository<EventSnapshot, Long> {
}
