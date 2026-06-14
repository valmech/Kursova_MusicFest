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
import ua.opnu.labwork2.DTO.Artist.ArtistResponse;
import ua.opnu.labwork2.DTO.Fest.FestivalCreateRequest;
import ua.opnu.labwork2.DTO.Fest.FestivalResponse;
import ua.opnu.labwork2.DTO.Fest.FestivalUpdateRequest;
import ua.opnu.labwork2.model.Artist;
import ua.opnu.labwork2.model.Festival;
import ua.opnu.labwork2.service.FestivalService;

import java.util.List;

@RestController
@RequestMapping("/festivals")
@Tag(name = "Управління фестивалями", description = "Операції для створення, оновлення, видалення та перегляду інформації про музичні фестивалі та їх учасників")
public class FestivalController {

    private final FestivalService festivalService;

    @Autowired
    public FestivalController(FestivalService festivalService){
        this.festivalService = festivalService;
    }

    @PostMapping
    @Operation(summary = "Створити новий фестиваль", description = "Додає новий музичний фестиваль до бази даних. Валідація полів: name та city є обов'язковими, не можуть складатися лише з пробілів та мають бути довжиною від 2 до 150 символів. Дати startDate та endDate повинні бути валідними датами, причому endDate не може бути раніше за startDate.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Фестиваль створено", content = @Content(schema = @Schema(implementation = FestivalResponse.class))),
            @ApiResponse(responseCode = "400", description = "Некоректний запит — помилка валідації", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Конфлікт — ресурс уже існує", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<FestivalResponse> createNewFestivals(@Valid @RequestBody FestivalCreateRequest request){
        Festival created = festivalService.createNewFest(toFestival(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(toFestivalResponse(created));
    }

    @GetMapping
    @Operation(summary = "Отримати список усіх фестивалів", description = "Повертає повний список зареєстрованих музичних фестивалів у форматі Response DTO. Запобігає циклічній рекурсії.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список фестивалів", content = @Content(schema = @Schema(implementation = FestivalResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<List<FestivalResponse>> getAllFestivals(){
        return ResponseEntity.ok(festivalService.getListFest().stream().map(this::toFestivalResponse).toList());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Знайти фестиваль за ID", description = "Шукає музичний фестиваль в базі даних. Якщо фестиваль з таким ідентифікатором не існує, видає ResourceNotFoundException (404).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Фестиваль знайдено", content = @Content(schema = @Schema(implementation = FestivalResponse.class))),
            @ApiResponse(responseCode = "404", description = "Фестиваль не знайдено", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<FestivalResponse> getOneFestival(@PathVariable Long id){
        Festival festival = festivalService.getInfoFest(id);
        return festival != null ? ResponseEntity.ok(toFestivalResponse(festival)) : ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}")
    @Operation(summary = "Оновити дані фестивалю", description = "Оновлює інформацію про існуючий музичний фестиваль за його ID. Застосовуються ті самі правила валідації полів (від 2 до 150 символів, відсутність порожніх пробілів для name та city, а також правильність дат startDate та endDate). Якщо фестиваль з таким ідентифікатором не існує, видає ResourceNotFoundException (404).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Фестиваль оновлено", content = @Content(schema = @Schema(implementation = FestivalResponse.class))),
            @ApiResponse(responseCode = "400", description = "Некоректний запит — помилка валідації", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Фестиваль не знайдено", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<FestivalResponse> updateFestivals(@PathVariable Long id, @Valid @RequestBody FestivalUpdateRequest request){
       Festival updated =  festivalService.putNewInfo(id, toFestival(request));
        return updated != null ? ResponseEntity.ok(toFestivalResponse(updated)) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Видалити фестиваль", description = "Видаляє музичний фестиваль з бази даних за його ID. Якщо фестиваль з таким ідентифікатором не існує, видає ResourceNotFoundException (404).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Фестиваль видалено", content = @Content(schema = @Schema(implementation = String.class))),
            @ApiResponse(responseCode = "404", description = "Фестиваль не знайдено", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<String> deleteFestivals(@PathVariable Long id){
        festivalService.deleteFest(id);
        return ResponseEntity.ok("Festival " + id + " was deleted");
    }

    @GetMapping("/{id}/artists")
    @Operation(summary = "Отримати список артистів фестивалю", description = "Повертає список артистів, які беруть участь у вказаному музичному фестивалі. Якщо фестиваль з таким ідентифікатором не існує, видає ResourceNotFoundException (404). Запобігає циклічній рекурсії.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список артистів фестивалю", content = @Content(schema = @Schema(implementation = ArtistResponse.class))),
            @ApiResponse(responseCode = "404", description = "Фестиваль не знайдено", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<List<ArtistResponse>> getFestArtist(@PathVariable Long id){
        var artists = festivalService.getArtFest(id);
        return artists != null
                ? ResponseEntity.ok(artists.stream().map(this::toArtistResponse).toList())
                : ResponseEntity.notFound().build();
    }

    private Festival toFestival(FestivalCreateRequest request) {
        Festival festival = new Festival();
        festival.setName(request.getName());
        festival.setCity(request.getCity());
        festival.setStartDate(request.getStartDate());
        festival.setEndDate(request.getEndDate());
        return festival;
    }

    private Festival toFestival(FestivalUpdateRequest request) {
        Festival festival = new Festival();
        festival.setName(request.getName());
        festival.setCity(request.getCity());
        festival.setStartDate(request.getStartDate());
        festival.setEndDate(request.getEndDate());
        return festival;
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

    private ArtistResponse toArtistResponse(Artist artist) {
        return new ArtistResponse(artist.getId(), artist.getName(), artist.getGenre(), artist.getCountry());
    }
}
