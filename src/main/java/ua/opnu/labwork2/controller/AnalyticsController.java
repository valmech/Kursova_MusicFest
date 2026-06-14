package ua.opnu.labwork2.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

@RestController
@RequestMapping("/analytics")
public class AnalyticsController {

    @GetMapping("/festivals")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Результат аналітики", content = @Content(schema = @Schema(implementation = String.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<String> analysisTotalFestivals(){
        return ResponseEntity.ok("Результат: Загальна кількість фестивалів становить 15");
    }

    @GetMapping("/artists")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Результат аналітики", content = @Content(schema = @Schema(implementation = String.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<String> analysisArtists(){
        return ResponseEntity.ok("Кількість артистів – 40");
    }

    @GetMapping("/visitors")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Результат аналітики", content = @Content(schema = @Schema(implementation = String.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<String> analysisVisitors(){
        return ResponseEntity.ok("Кількість відвідувачів – 120 осіб");
    }

    @GetMapping("/performances/by-stage")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Результат аналітики", content = @Content(schema = @Schema(implementation = String.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<String> analysisPerformance(){
        return ResponseEntity.ok("Кількість виступів – 4");
    }

    @GetMapping("/festivals/popular")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Результат аналітики", content = @Content(schema = @Schema(implementation = String.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<String> analysisPopularFestivals(){
        return ResponseEntity.ok("Найпопулярніші фестивалі - це «UK music» та «Jazz Fest»");
    }
}
