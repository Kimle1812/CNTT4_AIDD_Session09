package com.pawcare.repository;

import com.pawcare.entity.StayRescheduleHistory;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StayRescheduleHistoryRepository extends JpaRepository<StayRescheduleHistory, Long> {
  List<StayRescheduleHistory> findByStayIdOrderByCreatedSequenceAscIdAsc(Long stayId);
}
