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
@RequestMapping("/actuator")
public class ActuatorController {

    @GetMapping("/health")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Стан сервісу", content = @Content(schema = @Schema(implementation = String.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<String> actuatorHealth(){
        return ResponseEntity.ok("Service status: running");
    }

    @GetMapping("/metrics")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Метрики сервісу", content = @Content(schema = @Schema(implementation = String.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<String> actuatorMetrics(){
        return ResponseEntity.ok("List of metrics");
    }

    @GetMapping("/prometeus")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Метрики Prometheus", content = @Content(schema = @Schema(implementation = String.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<String> actuatorPrometeus(){
        return ResponseEntity.ok("Metrics for system");
    }

}
