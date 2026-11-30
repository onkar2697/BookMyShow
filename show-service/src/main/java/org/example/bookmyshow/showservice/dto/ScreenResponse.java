package org.example.bookmyshow.showservice.dto;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class ScreenResponse {
    private Long id;
    private String name;
    private boolean active;
    private Long theatreId;
    private String theatreName;
    private Long screenTypeId;
    private String screenType;
}
