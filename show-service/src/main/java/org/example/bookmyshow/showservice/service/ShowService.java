package org.example.bookmyshow.showservice.service;

import lombok.RequiredArgsConstructor;
import org.example.bookmyshow.showservice.client.MovieClient;
import org.example.bookmyshow.showservice.client.TheatreClient;
import org.example.bookmyshow.showservice.dto.MovieResponse;
import org.example.bookmyshow.showservice.dto.ScreenResponse;
import org.example.bookmyshow.showservice.dto.ShowRequest;
import org.example.bookmyshow.showservice.dto.ShowResponse;
import org.example.bookmyshow.showservice.entity.Show;
import org.example.bookmyshow.showservice.entity.ShowStatus;
import org.example.bookmyshow.showservice.exception.ResourceNotFoundException;
import org.example.bookmyshow.showservice.mapper.ShowMapper;
import org.example.bookmyshow.showservice.repository.ShowRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ShowService {

    private final ShowRepository showRepository;
    private final ShowMapper showMapper;
    private final MovieClient movieClient;
    private final TheatreClient theatreClient;


    //get shows detail
    private ShowResponse toShowResponseWithDetails(Show show) {

        // Map fields from Show
        ShowResponse response = showMapper.toResponse(show);

        // get movie details
        MovieResponse movie = movieClient.getMovieById(show.getMovieId());

        // get screen and theatre details
        ScreenResponse screen = theatreClient.getScreenById(show.getScreenId());

        // Add the information to response
        response.setMovieTitle(movie.getTitle());
        response.setScreenName(screen.getName());
        response.setTheatreName(screen.getTheatreName());

        return response;
    }

    //Create show
    @Transactional
    public ShowResponse createShow(ShowRequest request) {

        validateMovieAndScreen(request);

        validateShowTimes(
                request.getStartTime(),
                request.getEndTime()
        );

        validateScreenSchedule(
                request.getScreenId(),
                request.getStartTime(),
                request.getEndTime(),
                request.getBufferMinutes() == null ? 15 : request.getBufferMinutes(),
                null
        );

        Show show = showMapper.toEntity(request);
        Show savedShow = showRepository.save(show);

        return toShowResponseWithDetails(savedShow);
    }

    //Validate movie and screen to host show
    private void validateMovieAndScreen(ShowRequest request) {

        // Validate movie through Movie Service
        MovieResponse movie = movieClient.getMovieById(
                request.getMovieId()
        );

        if (movie == null || movie.getId() == null) {
            throw new ResourceNotFoundException(
                    "Movie not found with id: " + request.getMovieId()
            );
        }

        if ("ARCHIVED".equalsIgnoreCase(movie.getStatus())) {
            throw new IllegalArgumentException(
                    "Cannot schedule a show for an archived movie"
            );
        }

        // Validate screen through Theatre Service
        ScreenResponse screen = theatreClient.getScreenById(
                request.getScreenId()
        );

        if (screen == null || screen.getId() == null) {
            throw new ResourceNotFoundException(
                    "Screen not found with id: " + request.getScreenId()
            );
        }

        if (!screen.isActive()) {
            throw new IllegalArgumentException(
                    "Cannot schedule a show on an inactive screen"
            );
        }

        // Validate requested screen type
        if (screen.getScreenTypeId() == null ||
                !screen.getScreenTypeId().equals(request.getScreenTypeId())) {

            throw new IllegalArgumentException(
                    "Screen type does not match the selected screen"
            );
        }
    }

    //get show details by id
    @Transactional(readOnly = true)
    public ShowResponse getShowById(Long id) {

        Show show = getShowEntity(id);

        return toShowResponseWithDetails(show);
    }

    //get all shows
    @Transactional(readOnly = true)
    public Page<ShowResponse> getAllShows(Pageable pageable) {

        return showRepository.findAll(pageable)
                .map(this::toShowResponseWithDetails);
    }

    //get show details by screen
    @Transactional(readOnly = true)
    public Page<ShowResponse> getShowsByScreen(
            Long screenId,
            Pageable pageable) {

        return showRepository.findByScreenId(screenId, pageable)
                .map(this::toShowResponseWithDetails);
    }

    //Update show details
    @Transactional
    public ShowResponse updateShow(Long id, ShowRequest request) {

        Show existingShow = getShowEntity(id);

        if (existingShow.getStatus() != ShowStatus.SCHEDULED) {
            throw new IllegalArgumentException(
                    "Only scheduled shows can be updated"
            );
        }

        validateMovieAndScreen(request);

        validateShowTimes(
                request.getStartTime(),
                request.getEndTime()
        );

        validateScreenSchedule(
                request.getScreenId(),
                request.getStartTime(),
                request.getEndTime(),
                request.getBufferMinutes() == null ? 15 : request.getBufferMinutes(),
                id
        );

        showMapper.updateEntity(existingShow, request);

        Show updatedShow = showRepository.save(existingShow);

        return toShowResponseWithDetails(updatedShow);
    }

    //Can//cel show
    @Transactional
    public ShowResponse cancelShow(Long id) {

        Show show = getShowEntity(id);

        if (show.getStatus() != ShowStatus.SCHEDULED) {
            throw new IllegalArgumentException(
                    "Only scheduled shows can be cancelled"
            );
        }

        show.setStatus(ShowStatus.CANCELLED);

        return toShowResponseWithDetails(showRepository.save(show));
    }


    @Transactional
    public ShowResponse completeShow(Long id) {

        Show show = getShowEntity(id);

        if (show.getStatus() != ShowStatus.SCHEDULED) {
            throw new IllegalArgumentException(
                    "Only scheduled shows can be marked completed"
            );
        }

        show.setStatus(ShowStatus.COMPLETED);

        return toShowResponseWithDetails(showRepository.save(show));
    }

    private Show getShowEntity(Long id) {

        return showRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Show not found with id: " + id
                        )
                );
    }

    //Validate show timing
    private void validateShowTimes(
            LocalDateTime startTime,
            LocalDateTime endTime) {

        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException(
                    "Show end time must be after start time"
            );
        }
    }

    private void validateScreenSchedule(
            Long screenId,
            LocalDateTime newStart,
            LocalDateTime newEnd,
            Integer newBuffer,
            Long excludeShowId) {

        var scheduledShows = showRepository.findByScreenIdAndStatus(
                screenId,
                ShowStatus.SCHEDULED
        );

        for (Show existing : scheduledShows) {

            if (excludeShowId != null &&
                    existing.getId().equals(excludeShowId)) {
                continue;
            }

            LocalDateTime existingEndWithBuffer =
                    existing.getEndTime().plusMinutes(
                            existing.getBufferMinutes()
                    );

            LocalDateTime newEndWithBuffer =
                    newEnd.plusMinutes(newBuffer);

            boolean conflict =
                    newStart.isBefore(existingEndWithBuffer)
                            && existing.getStartTime().isBefore(newEndWithBuffer);

            if (conflict) {
                throw new IllegalArgumentException(
                        "Screen " + screenId +
                                " already has a show scheduled during this time or buffer period"
                );
            }
        }
    }

    //Get show details by movies
    public Page<ShowResponse> getShowsByMovie(Long movieId, Pageable pageable) {
        return showRepository.findByMovieId(movieId, pageable)
                .map(this::toShowResponseWithDetails);
    }
}
