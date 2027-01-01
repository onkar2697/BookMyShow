
package org.example.bookmyshow.bookingservice.service;

import lombok.RequiredArgsConstructor;
import org.example.bookmyshow.bookingservice.client.*;
import org.example.bookmyshow.bookingservice.dto.*;
import org.example.bookmyshow.bookingservice.entity.Booking;
import org.example.bookmyshow.bookingservice.entity.BookingSeat;
import org.example.bookmyshow.bookingservice.entity.SeatLock;
import org.example.bookmyshow.bookingservice.enums.BookingStatus;
import org.example.bookmyshow.bookingservice.enums.SeatLockStatus;
import org.example.bookmyshow.bookingservice.exception.BookingNotFoundException;
import org.example.bookmyshow.bookingservice.exception.InvalidBookingRequestException;
import org.example.bookmyshow.bookingservice.exception.SeatAlreadyBookedException;
import org.example.bookmyshow.bookingservice.exception.SeatLockedException;
import org.example.bookmyshow.bookingservice.mapper.BookingMapper;
import org.example.bookmyshow.bookingservice.repository.BookingRepository;
import org.example.bookmyshow.bookingservice.repository.BookingSeatRepository;
import org.example.bookmyshow.bookingservice.repository.SeatLockRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final BookingMapper bookingMapper;
    private final BookingSeatRepository bookingSeatRepository;
    private final SeatLockRepository seatLockRepository;
    private final TimeLimitedShowClient timeLimitedShowClient;
    private final TimeLimitedUserClient timeLimitedUserClient;
    private final TimeLimitedTheatreClient timeLimitedTheatreClient;
//    private final RetryableUserClient retryableUserClient;
//    private final RetryableTheatreClient retryableTheatreClient;

    // Get booking by ID
    @Transactional(readOnly = true)
    public BookingResponse getBookingById(Long id) {

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() ->
                        new BookingNotFoundException("Booking not found with id: " + id));

        return bookingMapper.toBookingResponse(booking);
    }

    // Get booking by reference
    @Transactional(readOnly = true)
    public BookingResponse getBookingByReference(String reference) {

        Booking booking = bookingRepository.findByBookingReference(reference)
                .orElseThrow(() ->
                        new BookingNotFoundException("Booking not found: " + reference));

        return bookingMapper.toBookingResponse(booking);
    }

    // Get bookings by user ID with pagination
    @Transactional(readOnly = true)
    public Page<BookingResponse> getBookingsByUserId(
            Long userId, Pageable pageable) {

        return bookingRepository
                .findAllByUserIdOrderByCreatedAtDesc(userId, pageable)
                .map(bookingMapper::toBookingResponse);
    }

    // Validate the duplicate seats
    private void validateDuplicateSeats(List<Long> seatIds) {

        if (seatIds.stream().distinct().count() != seatIds.size()) {
            throw new InvalidBookingRequestException(
                    "Duplicate seats are not allowed"
            );
        }
    }

    // Validate seat availability
    private void validateSeatAvailability(
            Long showId,
            Long userId,
            List<Long> seatIds) {

        LocalDateTime now = LocalDateTime.now();

        for (Long seatId : seatIds) {

            // Check whether the seat is already booked
            boolean alreadyBooked =
                    bookingSeatRepository
                            .existsByBooking_ShowIdAndBooking_StatusAndSeatId(
                                    showId,
                                    BookingStatus.CONFIRMED,
                                    seatId
                            );

            if (alreadyBooked) {
                throw new SeatAlreadyBookedException(
                        "Seat " + seatId + " is already booked"
                );
            }

            // Check whether another user holds an active lock
            List<SeatLock> activeLocks =
                    seatLockRepository
                            .findAllByShowIdAndSeatIdAndStatusAndExpiresAtAfter(
                                    showId,
                                    seatId,
                                    SeatLockStatus.LOCKED,
                                    now
                            );

            boolean lockedByAnotherUser = activeLocks.stream()
                    .anyMatch(lock -> !lock.getUserId().equals(userId));

            if (lockedByAnotherUser) {
                throw new SeatLockedException(
                        "Seat " + seatId + " is currently locked by another user"
                );
            }
        }
    }

    // Create seat locks
    private void createSeatLocks(
            Long showId,
            Long userId,
            Long bookingId,
            List<Long> seatIds) {

        LocalDateTime now = LocalDateTime.now();

        for (Long seatId : seatIds) {

            SeatLock seatLock = seatLockRepository
                    .findByShowIdAndSeatIdForUpdate(showId, seatId)
                    .orElseGet(SeatLock::new);

            // Existing active lock belongs to another user
            if (seatLock.getId() != null
                    && seatLock.getStatus() == SeatLockStatus.LOCKED
                    && seatLock.getExpiresAt().isAfter(now)
                    && !seatLock.getUserId().equals(userId)) {

                throw new SeatLockedException(
                        "Seat " + seatId + " is currently locked by another user"
                );
            }

            seatLock.setShowId(showId);
            seatLock.setSeatId(seatId);
            seatLock.setUserId(userId);
            seatLock.setBookingId(bookingId);
            seatLock.setStatus(SeatLockStatus.LOCKED);
            seatLock.setLockedAt(now);
            seatLock.setExpiresAt(now.plusMinutes(5));

            seatLockRepository.save(seatLock);
        }
    }

    //Create booking
    @Transactional
    public BookingResponse createBooking(BookingRequest request) {

        // 1. Validate duplicate seats
        validateDuplicateSeats(request.getSeatIds());

        // 2. Validate user
//        UserResponse user =
//                retryableUserClient.getUserById(request.getUserId());

        UserResponse user = timeLimitedUserClient
                .getUserById(request.getUserId())
                .join();

        // 3. Fetch show details
        ShowResponse show =  timeLimitedShowClient
                .getShowById(request.getShowId())
                .join();

        if (!"SCHEDULED".equalsIgnoreCase(show.getStatus())) {
            throw new InvalidBookingRequestException(
                    "Booking is not allowed for this show"
            );
        }

        // 4. Fetch seat details and trusted prices
        Map<Long, TheatreSeatResponse> seatDetails =
                fetchRequestedSeats(show.getScreenId(), request.getSeatIds());

        // 5. Validate seat availability
        validateSeatAvailability(
                request.getShowId(),
                request.getUserId(),
                request.getSeatIds()
        );

        // 6. Create booking
        Booking booking = new Booking();
        booking.setBookingReference(UUID.randomUUID().toString());
        booking.setUserId(request.getUserId());
        booking.setShowId(request.getShowId());
        booking.setStatus(BookingStatus.PENDING);

        BigDecimal totalAmount = BigDecimal.ZERO;

        // 7. Create booking seats and calculate total
        for (Long seatId : request.getSeatIds()) {

            TheatreSeatResponse seat = seatDetails.get(seatId);
            BigDecimal price = seat.getBasePrice();

            BookingSeat bookingSeat = new BookingSeat();
            bookingSeat.setSeatId(seatId);
            bookingSeat.setSeatNumber(seat.getSeatNumber());
            bookingSeat.setPrice(price);

            booking.addBookingSeat(bookingSeat);

            totalAmount = totalAmount.add(price);
        }

        booking.setTotalAmount(totalAmount);

        // 8. Save booking
        Booking savedBooking = bookingRepository.save(booking);

        // 9. Create seat locks
        createSeatLocks(
                request.getShowId(),
                request.getUserId(),
                savedBooking.getId(),
                request.getSeatIds()
        );

        return bookingMapper.toBookingResponse(savedBooking);
    }

    // Confirm booking after successful payment
    @Transactional
    public BookingResponse confirmBooking(Long bookingId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new BookingNotFoundException(
                                "Booking not found with id: " + bookingId
                        ));

        // Make the operation safe for repeated confirmation calls
        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            return bookingMapper.toBookingResponse(booking);
        }

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new InvalidBookingRequestException(
                    "Only pending bookings can be confirmed"
            );
        }

        // Update booking status
        booking.setStatus(BookingStatus.CONFIRMED);

        // Mark associated seat locks as BOOKED
        List<SeatLock> seatLocks =
                seatLockRepository.findAllByBookingId(bookingId);

        for (SeatLock seatLock : seatLocks) {
            seatLock.setStatus(SeatLockStatus.BOOKED);
        }

        bookingRepository.save(booking);

        return bookingMapper.toBookingResponse(booking);
    }


    // Mark booking as failed after payment failure
    @Transactional
    public BookingResponse failBooking(Long bookingId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new BookingNotFoundException(
                                "Booking not found with id: " + bookingId
                        ));

        //repeated failure calls safe
        if (booking.getStatus() == BookingStatus.FAILED) {
            return bookingMapper.toBookingResponse(booking);
        }

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new InvalidBookingRequestException(
                    "Only pending bookings can be marked as failed"
            );
        }

        // Update booking status
        booking.setStatus(BookingStatus.FAILED);

        // Release associated seat locks
        List<SeatLock> seatLocks =
                seatLockRepository.findAllByBookingId(bookingId);

        for (SeatLock seatLock : seatLocks) {
            if (seatLock.getStatus() == SeatLockStatus.LOCKED) {
                seatLock.setStatus(SeatLockStatus.RELEASED);
            }
        }

        bookingRepository.save(booking);

        return bookingMapper.toBookingResponse(booking);
    }

    private Map<Long, TheatreSeatResponse> fetchRequestedSeats(
            Long screenId,
            List<Long> requestedSeatIds) {

        Map<Long, TheatreSeatResponse> seatMap = new HashMap<>();
        Set<Long> requestedIds = new HashSet<>(requestedSeatIds);

        int page = 0;
        int totalPages;

        do {
//            TheatreSeatPageResponse response =
//                    retryableTheatreClient.getSeatsByScreenId(screenId, page, 100);

            //time annd rate limit
            TheatreSeatPageResponse response = timeLimitedTheatreClient
                    .getSeatsByScreenId(screenId, page, 100)
                    .join();

            if (response == null || response.getContent() == null) {
                throw new InvalidBookingRequestException(
                        "Unable to retrieve seats from Theatre Service"
                );
            }

            for (TheatreSeatResponse seat : response.getContent()) {

                if (!requestedIds.contains(seat.getId())) {
                    continue;
                }

                if (!seat.isActive()) {
                    throw new InvalidBookingRequestException(
                            "Seat " + seat.getSeatNumber() + " is inactive"
                    );
                }

                if (!screenId.equals(seat.getScreenId())) {
                    throw new InvalidBookingRequestException(
                            "Seat does not belong to the requested screen"
                    );
                }

                if (seat.getBasePrice() == null
                        || seat.getBasePrice().signum() <= 0) {
                    throw new InvalidBookingRequestException(
                            "Invalid price for seat: " + seat.getId()
                    );
                }

                seatMap.put(seat.getId(), seat);
            }

            totalPages = response.getTotalPages();
            page++;

        } while (page < totalPages);

        for (Long seatId : requestedSeatIds) {
            if (!seatMap.containsKey(seatId)) {
                throw new InvalidBookingRequestException(
                        "Seat not found for this screen: " + seatId
                );
            }
        }

        return seatMap;
    }
}
