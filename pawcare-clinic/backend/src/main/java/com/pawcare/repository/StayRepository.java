package com.pawcare.repository;

import com.pawcare.entity.Stay;
import com.pawcare.enums.StayStatus;
import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface StayRepository extends JpaRepository<Stay, Long> {
  List<Stay> findAllByOrderByIdAsc();
  @Query("select s from Stay s where lower(s.petName) like lower(concat('%', :petName, '%')) and (:status is null or s.status = :status) order by s.id asc")
  List<Stay> search(@Param("petName") String petName, @Param("status") StayStatus status);
  long countByCheckInDateAndKennelTypeAndStatus(LocalDate date, String cageType, StayStatus status);
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select s from Stay s where s.id = :id")
  Optional<Stay> findByIdForUpdate(@Param("id") Long id);
  @Query(value="SELECT GET_LOCK(:lockName, 10)", nativeQuery=true)
  Integer acquireNamedLock(@Param("lockName") String lockName);
  @Query(value="SELECT RELEASE_LOCK(:lockName)", nativeQuery=true)
  Integer releaseNamedLock(@Param("lockName") String lockName);
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select s from Stay s where s.checkInDate = :date and s.kennelType = :cageType and s.status = com.pawcare.enums.StayStatus.BOOKED")
  List<Stay> findCapacityRowsForUpdate(@Param("date") LocalDate date, @Param("cageType") String cageType);
}
