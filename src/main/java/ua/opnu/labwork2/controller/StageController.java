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
import ua.opnu.labwork2.DTO.Fest.FestivalResponse;
import ua.opnu.labwork2.DTO.Stage.StageCreateRequest;
import ua.opnu.labwork2.DTO.Stage.StageResponse;
import ua.opnu.labwork2.DTO.Stage.StageUpdateRequest;
import ua.opnu.labwork2.model.Festival;
import ua.opnu.labwork2.model.Stage;
import ua.opnu.labwork2.service.StageService;

import java.util.List;

@RestController
@RequestMapping("/stages")
@Tag(name = "Управління сценами", description = "Операції для створення, оновлення, видалення та перегляду інформації про сцени музичних фестивалів та їх зв'язок з фестивалями")
public class StageController {

    private final StageService stageService;

    @Autowired
    public StageController(StageService stageService){
        this.stageService = stageService;
    }

    @PostMapping
    @Operation(summary = "Створити нову сцену", description = "Додає нову сцену до бази даних. Валідація полів: name є обов'язковим, не може складатися лише з пробілів та має бути довжиною від 2 до 150 символів. capacity має бути додатнім числом, а festivalId має зсилатися на існуючий фестиваль у базі.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Сцена створена", content = @Content(schema = @Schema(implementation = StageResponse.class))),
            @ApiResponse(responseCode = "400", description = "Некоректний запит — помилка валідації", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Не знайдено пов'язаний фестиваль", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<StageResponse> createNewStages(@Valid @RequestBody StageCreateRequest request){
        Stage created = stageService.createNewStage(toStage(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(toStageResponse(created));
    }

    @GetMapping
    @Operation(summary = "Отримати список усіх сцен", description = "Повертає повний список зареєстрованих сцен у форматі Response DTO. Запобігає циклічній рекурсії.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список сцен", content = @Content(schema = @Schema(implementation = StageResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<List<StageResponse>> getListStage(){
        return ResponseEntity.ok(stageService.getListStage().stream().map(this::toStageResponse).toList());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Знайти сцену за ID", description = "Шукає сцену в базі даних. Якщо сцена з таким ідентифікатором не існує, видає ResourceNotFoundException (404).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Сцена знайдена", content = @Content(schema = @Schema(implementation = StageResponse.class))),
            @ApiResponse(responseCode = "404", description = "Сцена не знайдена", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<StageResponse> getInfoStage(@PathVariable Long id){
        Stage stage = stageService.getInfoStage(id);
        return stage != null ? ResponseEntity.ok(toStageResponse(stage)) : ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}")
    @Operation(summary = "Оновити дані сцени", description = "Оновлює інформацію про існуючу сцену за її ID. Застосовуються ті самі правила валідації полів (від 2 до 150 символів для name, положительное число для capacity, а также существующий festivalId). Якщо сцена з таким ідентифікатором не існує, видає ResourceNotFoundException (404).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Сцена оновлена", content = @Content(schema = @Schema(implementation = StageResponse.class))),
            @ApiResponse(responseCode = "400", description = "Некоректний запит — помилка валідації", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Сцена не знайдена", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<StageResponse> updateStage(@PathVariable Long id, @Valid @RequestBody StageUpdateRequest request){
        Stage updated = stageService.updateStage(id, toStage(request));
        return updated != null ? ResponseEntity.ok(toStageResponse(updated)) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Видалити сцену", description = "Видаляє сцену з бази даних за її ID. Якщо сцена з таким ідентифікатором не існує, видає ResourceNotFoundException (404).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Сцена видалена", content = @Content(schema = @Schema(implementation = String.class))),
            @ApiResponse(responseCode = "404", description = "Сцена не знайдена", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<String> deleteStage(@PathVariable Long id){
        stageService.geleteStage(id);
        return ResponseEntity.ok("Сцену  " + id + " видалено");
    }

    @GetMapping("/{id}/festival")
    @Operation(summary = "Отримати інформацію про фестиваль для сцени", description = "Повертає інформацію про фестиваль, до якого належить сцена, у форматі FestivalResponse. Якщо сцена з таким ідентифікатором не існує або не має пов'язаного фестивалю, видає ResourceNotFoundException (404).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Фестиваль для сцени", content = @Content(schema = @Schema(implementation = FestivalResponse.class))),
            @ApiResponse(responseCode = "404", description = "Сцена або фестиваль не знайдені", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<FestivalResponse> getFestStage(@PathVariable Long id){
        Festival festival = stageService.getFestStage(id);
        return festival != null ? ResponseEntity.ok(toFestivalResponse(festival)) : ResponseEntity.notFound().build();
    }

    private Stage toStage(StageCreateRequest request) {
        Stage stage = new Stage();
        stage.setName(request.getName());
        stage.setCapacity(request.getCapacity());
        stage.setFestival(new Festival(request.getFestivalId()));
        return stage;
    }

    private Stage toStage(StageUpdateRequest request) {
        Stage stage = new Stage();
        stage.setName(request.getName());
        stage.setCapacity(request.getCapacity());
        stage.setFestival(new Festival(request.getFestivalId()));
        return stage;
    }

    private StageResponse toStageResponse(Stage stage) {
        return new StageResponse(stage.getId(), stage.getName(), stage.getCapacity());
    }

    private FestivalResponse toFestivalResponse(Festival festival) {
        return new FestivalResponse(
                festival.getId(),
                festival.getName(),
                festival.getCity(),
                festival.getStartDate(),
                festival.getEndDate()
        );
    }
}
