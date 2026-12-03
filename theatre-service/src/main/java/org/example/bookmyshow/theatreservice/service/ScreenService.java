package org.example.bookmyshow.theatreservice.service;


import lombok.RequiredArgsConstructor;
import org.example.bookmyshow.theatreservice.dto.ScreenRequestDTO;
import org.example.bookmyshow.theatreservice.dto.ScreenResponseDTO;
import org.example.bookmyshow.theatreservice.entity.Screen;
import org.example.bookmyshow.theatreservice.entity.ScreenType;
import org.example.bookmyshow.theatreservice.entity.Theatre;
import org.example.bookmyshow.theatreservice.mapper.ScreenMapper;
import org.example.bookmyshow.theatreservice.repository.ScreenRepository;
import org.example.bookmyshow.theatreservice.repository.ScreenTypeRepository;
import org.example.bookmyshow.theatreservice.repository.SeatRepository;
import org.example.bookmyshow.theatreservice.repository.TheatreRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ScreenService {
    private final ScreenTypeRepository screenTypeRepository;
    private final TheatreRepository theatreRepository;
    private final ScreenRepository screenRepository;
    private final SeatRepository seatRepository;

    //Create Screen
    @Transactional
    public ScreenResponseDTO createScreen(ScreenRequestDTO dto) {

        Theatre theatre = theatreRepository.findById(dto.getTheatreId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Theatre not found with ID: " + dto.getTheatreId()
                ));

        if (!theatre.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot create screen for an inactive theatre"
            );
        }

        ScreenType screenType = screenTypeRepository.findById(dto.getScreenTypeId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Screen type with ID: " + dto.getScreenTypeId() + " does not exist"
                ));

        if (!screenType.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Selected screen type is inactive"
            );
        }

        if (screenRepository.existsByNameIgnoreCaseAndTheatre_Id(
                dto.getName(), dto.getTheatreId())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Screen already exists in this theatre"
            );
        }

        Screen screen = ScreenMapper.toEntity(dto, theatre, screenType);

        Screen savedScreen = screenRepository.save(screen);

        return ScreenMapper.toResponseDTO(savedScreen);
    }

    //get screen by Id
    @Transactional(readOnly = true)
    public ScreenResponseDTO getScreenById(Long screenId) {

        Screen screen = screenRepository.findById(screenId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Screen not found with ID: " + screenId
                ));

        return ScreenMapper.toResponseDTO(screen);
    }

    //get all screens
    @Transactional(readOnly = true)  // get all screen
    public Page<ScreenResponseDTO> getAllScreens(Pageable pageable) {
        return screenRepository.findAll(pageable)
                .map(ScreenMapper::toResponseDTO);
    }

    //get screen by theatre
    @Transactional(readOnly = true)  //get the screen by theatreid
    public Page<ScreenResponseDTO> getScreensByTheatre(Long theatreId, Pageable pageable) {

        if (!theatreRepository.existsById(theatreId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Theatre not found with ID: " + theatreId
            );
        }

        return screenRepository.findByTheatre_Id(theatreId,pageable)
                .map(ScreenMapper::toResponseDTO);
    }

    //update screens
    @Transactional
    public ScreenResponseDTO updateScreen(
            Long screenId, ScreenRequestDTO dto) {

        Screen screen = screenRepository.findById(screenId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Screen not found with ID: " + screenId
                ));

        Theatre theatre = theatreRepository.findById(dto.getTheatreId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Theatre not found with ID: " + dto.getTheatreId()
                ));

        if (!theatre.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot assign screen to an inactive theatre"
            );
        }

        ScreenType screenType = screenTypeRepository.findById(dto.getScreenTypeId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Screen type not found with ID: " + dto.getScreenTypeId()
                ));

        if (!screenType.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Selected screen type is inactive"
            );
        }

        if (screenRepository.existsByNameIgnoreCaseAndTheatre_IdAndIdNot(
                dto.getName(), dto.getTheatreId(), screenId)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Another screen with this name already exists in this theatre"
            );
        }

        ScreenMapper.updateEntity(screen, dto, theatre, screenType);

        return ScreenMapper.toResponseDTO(screen);
    }

    //deactivate screen
    @Transactional
    public void deactivateScreen(Long screenId) {

        Screen screen = screenRepository.findById(screenId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Screen not found with ID: " + screenId
                ));

        if (seatRepository.existsByScreen_IdAndActiveTrue(screenId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot deactivate screen while active seats exist"
            );
        }

        screen.setActive(false);
    }

}
