package org.example.bookmyshow.bookingservice.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class TheatreSeatPageResponse {
    private List<TheatreSeatResponse> content;
    private int totalPages;
}