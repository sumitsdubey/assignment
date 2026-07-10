package com.sumit.assignment_indiagold.repository;

import com.sumit.assignment_indiagold.entity.NotificationHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface NotificationHistoryRepository extends JpaRepository<NotificationHistory, Long> {
}
