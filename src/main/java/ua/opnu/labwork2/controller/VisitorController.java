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
import ua.opnu.labwork2.DTO.Visitor.VisitorCreateRequest;
import ua.opnu.labwork2.DTO.Visitor.VisitorResponse;
import ua.opnu.labwork2.DTO.Visitor.VisitorUpdateRequest;
import ua.opnu.labwork2.model.Festival;
import ua.opnu.labwork2.model.Visitor;
import ua.opnu.labwork2.service.VisitorService;

import java.util.List;

@RestController
@RequestMapping("/visitors")
@Tag(name = "Управління відвідувачами", description = "Операції для реєстрації, оновлення та перегляду інформації про відвідувачів музичних фестивалів та їх зв'язок з фестивалями")
public class VisitorController {

    private final VisitorService visitorService;

    @Autowired
    public VisitorController(VisitorService visitorService){
        this.visitorService = visitorService;
    }

    @PostMapping
    @Operation(summary = "Зареєструвати нового відвідувача", description = "Створює новий запис відвідувача. Перевіряє обмеження валідації: поля firstName та lastName є обов'язковими, не можуть складатися лише з пробілів та мають бути довжиною від 2 до 150 символів. Поле email має бути валідною адресою пошти та не бути пустим.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Відвідувач створений", content = @Content(schema = @Schema(implementation = VisitorResponse.class))),
            @ApiResponse(responseCode = "400", description = "Некоректний запит — помилка валідації", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Конфлікт — ресурс уже існує", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<VisitorResponse> createNewVisitor(@Valid @RequestBody VisitorCreateRequest request){
        Visitor created = visitorService.postNewVisitor(toVisitor(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(toVisitorResponse(created));
    }

    @GetMapping
    @Operation(summary = "Отримати список усіх відвідувачів", description = "Повертає повний список зареєстрованих відвідувачів у форматі Response DTO. Запобігає циклічній рекурсії.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список відвідувачів", content = @Content(schema = @Schema(implementation = VisitorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<List<VisitorResponse>> getListVisitor(){
        return ResponseEntity.ok(visitorService.getListVisit().stream().map(this::toVisitorResponse).toList());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Знайти відвідувача за ID", description = "Шукає відвідувача в базі даних. Якщо відвідувач з таким ідентифікатором не існує, видає ResourceNotFoundException (404).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Відвідувач знайдено", content = @Content(schema = @Schema(implementation = VisitorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Відвідувач не знайдений", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<VisitorResponse> getInfoVisitor(@PathVariable Long id){
        Visitor visitor = visitorService.getInfoVisitor(id);
        return visitor != null ? ResponseEntity.ok(toVisitorResponse(visitor)) : ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}")
    @Operation(summary = "Оновити дані відвідувача", description = "Оновлює інформацію про існуючого відвідувача за його ID. Застосовуються ті самі правила валідації полів (від 2 до 150 символів для firstName та lastName, а також валідний формат для email). Якщо відвідувач з таким ідентифікатором не існує, видає ResourceNotFoundException (404).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Відвідувач оновлений", content = @Content(schema = @Schema(implementation = VisitorResponse.class))),
            @ApiResponse(responseCode = "400", description = "Некоректний запит — помилка валідації", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Відвідувач не знайдений", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<VisitorResponse> updateVisitor(@PathVariable Long id, @Valid @RequestBody VisitorUpdateRequest request){
        Visitor updated = visitorService.updateInfoVisitor(id, toVisitor(request));
        return updated != null ? ResponseEntity.ok(toVisitorResponse(updated)) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Видалити відвідувача", description = "Видаляє відвідувача з бази даних за його ID. Якщо відвідувач з таким ідентифікатором не існує, видає ResourceNotFoundException (404).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Відвідувач видалено", content = @Content(schema = @Schema(implementation = String.class))),
            @ApiResponse(responseCode = "404", description = "Відвідувач не знайдений", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<String> deleteVisitor(@PathVariable Long id){
        visitorService.deleteVisitor(id);
        return ResponseEntity.ok("Гостя " + id + " видалено");
    }

    @GetMapping("/{id}/festivals")
    @Operation(summary = "Отримати фестивалі, які відвідує відвідувач", description = "Повертає список музичних фестивалів, які відвідувач відвідує. Якщо відвідувач з таким ідентифікатором не існує, видає ResourceNotFoundException (404).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список фестивалів відвідувача", content = @Content(schema = @Schema(implementation = FestivalResponse.class))),
            @ApiResponse(responseCode = "404", description = "Відвідувач не знайдений", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<List<FestivalResponse>> getVisitorsFest(@PathVariable Long id){
        List<Festival> festival = visitorService.getVisitorFest(id);
        return festival != null
                ? ResponseEntity.ok(festival.stream().map(this::toFestivalResponse).toList())
                : ResponseEntity.notFound().build();
    }

    private Visitor toVisitor(VisitorCreateRequest request) {
        Visitor visitor = new Visitor();
        visitor.setFirstName(request.getFirstName());
        visitor.setLastName(request.getLastName());
        visitor.setEmail(request.getEmail());
        return visitor;
    }

    private Visitor toVisitor(VisitorUpdateRequest request) {
        Visitor visitor = new Visitor();
        visitor.setFirstName(request.getFirstName());
        visitor.setLastName(request.getLastName());
        visitor.setEmail(request.getEmail());
        return visitor;
    }

    private VisitorResponse toVisitorResponse(Visitor visitor) {
        return new VisitorResponse(
                visitor.getId(),
                visitor.getFirstName(),
                visitor.getLastName(),
                visitor.getEmail()
        );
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

