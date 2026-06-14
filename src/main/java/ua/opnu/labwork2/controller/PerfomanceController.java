package ua.opnu.labwork2.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ua.opnu.labwork2.DTO.Performance.PerformanceCreateRequest;
import ua.opnu.labwork2.DTO.Performance.PerformanceResponse;
import ua.opnu.labwork2.DTO.Performance.PerformanceUpdateRequest;
import ua.opnu.labwork2.DTO.Stage.StageResponse;
import ua.opnu.labwork2.model.Artist;
import ua.opnu.labwork2.model.Performance;
import ua.opnu.labwork2.model.Stage;
import ua.opnu.labwork2.service.PerformanceService;

import java.util.List;

@RestController
@RequestMapping("/performances")
@Tag(name = "Управління виступами", description = "Операції для створення, оновлення, видалення та перегляду інформації про виступи артистів на сценах музичних фестивалів")
public class PerfomanceController {

    private final PerformanceService performanceService;

    @Autowired
    public PerfomanceController(PerformanceService performanceService){
        this.performanceService = performanceService;
    }

    @PostMapping
    @Operation(summary = "Створити новий виступ", description = "Додає новий виступ артиста на сцені музичного фестивалю до бази даних. Валідація полів: performanceTime має бути валідною датою та часом, durationMinutes має бути додатнім числом, а stageId и artistId мають зсилатися на існуючі записи в базі.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Виступ створено", content = @Content(schema = @Schema(implementation = PerformanceResponse.class))),
            @ApiResponse(responseCode = "400", description = "Некоректний запит — помилка валідації", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Не знайдено пов'язаний артист або сцена", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<PerformanceResponse> createNewPerformances(@Valid @RequestBody PerformanceCreateRequest request) {
        Performance created = performanceService.createPerf(toPerformance(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(toPerformanceResponse(created));
    }

    @GetMapping
    @Operation(summary = "Отримати список усіх виступів", description = "Повертає повний список зареєстрованих виступів у форматі Response DTO. Запобігає циклічній рекурсії.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список виступів", content = @Content(schema = @Schema(implementation = PerformanceResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<List<PerformanceResponse>> getAllPerformance() {
       return ResponseEntity.ok(performanceService.getAllPerf().stream().map(this::toPerformanceResponse).toList());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Знайти виступ за ID", description = "Шукає виступ в базі даних. Якщо виступ з таким ідентифікатором не існує, видає ResourceNotFoundException (404).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Виступ знайдено", content = @Content(schema = @Schema(implementation = PerformanceResponse.class))),
            @ApiResponse(responseCode = "404", description = "Виступ не знайдено", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<PerformanceResponse> getInformation(@PathVariable Long id) {
        Performance performance = performanceService.getInfoPerf(id);
        return performance != null ? ResponseEntity.ok(toPerformanceResponse(performance)) : ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}")
    @Operation(summary = "Оновити дані виступу", description = "Оновлює інформацію про існуючий виступ за його ID. Застосовуються ті самі правила валідації полів (валідна дата та час для performanceTime, положительное число для durationMinutes, а также существующие записи для stageId и artistId). Якщо виступ з таким ідентифікатором не існує, видає ResourceNotFoundException (404).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Виступ оновлено", content = @Content(schema = @Schema(implementation = PerformanceResponse.class))),
            @ApiResponse(responseCode = "400", description = "Некоректний запит — помилка валідації", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Виступ не знайдено", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<PerformanceResponse> updatePerformance(@PathVariable Long id, @Valid @RequestBody PerformanceUpdateRequest request) {
        Performance updated = performanceService.updatePerf(id, toPerformance(request));
        return updated != null ? ResponseEntity.ok(toPerformanceResponse(updated)) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Видалити виступ", description = "Видаляє виступ з бази даних за його ID. Якщо виступ з таким ідентифікатором не існує, видає ResourceNotFoundException (404).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Виступ видалено", content = @Content(schema = @Schema(implementation = String.class))),
            @ApiResponse(responseCode = "404", description = "Виступ не знайдено", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<String> deletePerformance(@PathVariable Long id){
        performanceService.deletePerf(id);
        return ResponseEntity.ok("ВИступ " + id + " видалено");
    }

    @GetMapping("/{id}/stages")
    @Operation(summary = "Отримати інформацію про сцену виступу", description = "Повертає інформацію про сцену, на якій відбувається виступ, у форматі Response DTO. Якщо виступ з таким ідентифікатором не існує, видає ResourceNotFoundException (404).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Інформація про сцену виступу", content = @Content(schema = @Schema(implementation = StageResponse.class))),
            @ApiResponse(responseCode = "404", description = "Виступ не знайдено", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<StageResponse> getPerformancePlace(@PathVariable Long id){
        Stage stage = performanceService.getPerfStage(id);
        return stage != null ? ResponseEntity.ok(toStageResponse(stage)) : ResponseEntity.notFound().build();
    }

    private Performance toPerformance(PerformanceCreateRequest request) {
        Performance performance = new Performance();
        performance.setPerformanceTime(request.getPerformanceTime());
        performance.setDurationMinutes(request.getDurationMinutes());
        performance.setStage(new Stage(request.getStageId()));
        performance.setArtist(new Artist(request.getArtistId()));
        return performance;
    }

    private Performance toPerformance(PerformanceUpdateRequest request) {
        Performance performance = new Performance();
        performance.setPerformanceTime(request.getPerformanceTime());
        performance.setDurationMinutes(request.getDurationMinutes());
        performance.setStage(new Stage(request.getStageId()));
        performance.setArtist(new Artist(request.getArtistId()));
        return performance;
    }

    private PerformanceResponse toPerformanceResponse(Performance performance) {
        return new PerformanceResponse(
                performance.getId(),
                performance.getPerformanceTime(),
                performance.getDurationMinutes()
        );
    }

    private StageResponse toStageResponse(Stage stage) {
        return new StageResponse(stage.getId(), stage.getName(), stage.getCapacity());
    }
}
