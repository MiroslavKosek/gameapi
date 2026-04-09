package cz.tul.stin.gameapi.model;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ExternalGame {
    private String title;
    private String genre;
    private String platform;
}
