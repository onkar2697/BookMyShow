
package org.example.bookmyshow.bookingservice.repository;

import jakarta.persistence.LockModeType;
import org.example.bookmyshow.bookingservice.entity.SeatLock;
import org.example.bookmyshow.bookingservice.enums.SeatLockStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SeatLockRepository extends JpaRepository<SeatLock, Long> {

    List<SeatLock> findAllByShowIdAndSeatIdAndStatusAndExpiresAtAfter(
            Long showId,
            Long seatId,
            SeatLockStatus status,
            LocalDateTime currentTime
    );

    List<SeatLock> findAllByUserIdAndStatusAndExpiresAtAfter(
            Long userId,
            SeatLockStatus status,
            LocalDateTime currentTime
    );

    List<SeatLock> findAllByExpiresAtBeforeAndStatus(
            LocalDateTime currentTime,
            SeatLockStatus status
    );

    Optional<SeatLock> findByShowIdAndSeatIdAndUserIdAndStatusAndExpiresAtAfter(
            Long showId,
            Long seatId,
            Long userId,
            SeatLockStatus status,
            LocalDateTime currentTime
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT sl FROM SeatLock sl
        WHERE sl.showId = :showId
        AND sl.seatId = :seatId
        """)
    Optional<SeatLock> findByShowIdAndSeatIdForUpdate(
            @Param("showId") Long showId,
            @Param("seatId") Long seatId
    );

    List<SeatLock> findAllByBookingId(Long bookingId);
}
