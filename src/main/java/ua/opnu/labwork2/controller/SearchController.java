package ua.opnu.labwork2.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import ua.opnu.labwork2.exception.BadRequestException;

@RestController
@RequestMapping("/search")
public class SearchController {

    @GetMapping("/festivals")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Результати пошуку", content = @Content(schema = @Schema(implementation = String.class))),
            @ApiResponse(responseCode = "400", description = "Некоректний запит — недійсний параметр query", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<String> searchFestivals(@RequestParam String query){
        validateQuery(query);
        return ResponseEntity.ok( query + " -OK");
    }

    @GetMapping("/artists")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Результати пошуку", content = @Content(schema = @Schema(implementation = String.class))),
            @ApiResponse(responseCode = "400", description = "Некоректний запит — недійсний параметр query", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<String> searchArtists(@RequestParam String query){
        validateQuery(query);
        return ResponseEntity.ok( query + " -OK");
    }

    @GetMapping("/visitors")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Результати пошуку", content = @Content(schema = @Schema(implementation = String.class))),
            @ApiResponse(responseCode = "400", description = "Некоректний запит — недійсний параметр query", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<String> searchVisitors(@RequestParam String query){
        validateQuery(query);
        return ResponseEntity.ok(query + " -OK");
    }

    private void validateQuery(String query) {
        if (query == null || query.isBlank()) {
            throw new BadRequestException("Параметр запиту не може бути порожнім");
        }
    }
}
