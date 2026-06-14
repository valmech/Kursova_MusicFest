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
import ua.opnu.labwork2.DTO.Artist.ArtistCreateRequest;
import ua.opnu.labwork2.DTO.Artist.ArtistResponse;
import ua.opnu.labwork2.DTO.Artist.ArtistUpdateRequest;
import ua.opnu.labwork2.DTO.Performance.PerformanceResponse;
import ua.opnu.labwork2.model.Artist;
import ua.opnu.labwork2.model.Performance;
import ua.opnu.labwork2.service.ArtistService;

import java.util.List;

@RestController
@RequestMapping("/artists")
@Tag(name = "Управління артистами", description = "Операції для реєстрації, оновлення та перегляду музичних виконавців і гуртів")
public class ArtistController {

    private final ArtistService artistService;

    @Autowired
    public ArtistController(ArtistService artistService) {
        this.artistService = artistService;
    }

    @PostMapping
    @Operation(summary = "Зареєструвати нового артиста", description = "Створює новий запис артиста. Перевіряє обмеження валідації: поля name, genre, country є обов'язковими, не можуть складатися лише з пробілів та мають бути довжиною від 2 до 150 символів.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Артист створений", content = @Content(schema = @Schema(implementation = ArtistResponse.class))),
            @ApiResponse(responseCode = "400", description = "Некоректний запит — помилка валідації", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Конфлікт — ресурс уже існує", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<ArtistResponse> createNewArtist(@Valid @RequestBody ArtistCreateRequest request){
        Artist created = artistService.createArtist(toArtist(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(toArtistResponse(created));
    }

    @GetMapping
    @Operation(summary = "Отримати список усіх артистів", description = "Повертає повний список зареєстрованих артистів у форматі Response DTO. Запобігає циклічній рекурсії.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список артистів", content = @Content(schema = @Schema(implementation = ArtistResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<List<ArtistResponse>> getAllArtist(){
        return ResponseEntity.ok(artistService.getAllArtist().stream().map(this::toArtistResponse).toList());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Знайти артиста за ID", description = "Шукає артиста в базі даних. Якщо артиста з таким ідентифікатором не існує, видає ResourceNotFoundException (404).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Артист знайдено", content = @Content(schema = @Schema(implementation = ArtistResponse.class))),
            @ApiResponse(responseCode = "404", description = "Артист не знайдений", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<ArtistResponse> getOneArtist(@PathVariable Long id){
        Artist artist = artistService.getInfoArtist(id);
        return artist != null ? ResponseEntity.ok(toArtistResponse(artist)) : ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}")
    @Operation(summary = "Оновити дані артиста", description = "Оновлює інформацію про існуючого артиста за його ID. Застосовуються ті самі правила валідації полів (від 2 до 150 символів, відсутність порожніх пробілів).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Артист оновлений", content = @Content(schema = @Schema(implementation = ArtistResponse.class))),
            @ApiResponse(responseCode = "400", description = "Некоректний запит — помилка валідації", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Артист не знайдений", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<ArtistResponse> updateArtist(@PathVariable Long id, @Valid @RequestBody ArtistUpdateRequest request){
        Artist updated = artistService.updateArtist(id, toArtist(request));
        return updated != null ? ResponseEntity.ok(toArtistResponse(updated)) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Видалити артиста", description = "Видаляє артиста з бази даних за його ID. Якщо артиста з таким ідентифікатором не існує, видає ResourceNotFoundException (404).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Артист видалено", content = @Content(schema = @Schema(implementation = String.class))),
            @ApiResponse(responseCode = "404", description = "Артист не знайдений", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<String> deleteArtist(@PathVariable Long id){
        artistService.delArtist(id);
        return ResponseEntity.ok("Artist " + id + " was deleted");
    }

    @GetMapping("/{id}/performances")
    @Operation(summary = "Отримати виступи артиста", description = "Повертає список усіх виступів, пов'язаних з певним артистом за його ID. Якщо артиста з таким ідентифікатором не існує, видає ResourceNotFoundException (404).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список виступів артиста", content = @Content(schema = @Schema(implementation = PerformanceResponse.class))),
            @ApiResponse(responseCode = "404", description = "Артист не знайдений", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера", content = @Content(schema = @Schema(implementation = ua.opnu.labwork2.DTO.ApiErrorResponse.class)))
    })
    public ResponseEntity<List<PerformanceResponse>> getPerfArtist(@PathVariable Long id){
        var performances = artistService.getFestArtist(id);
        return ResponseEntity.ok(performances.stream().map(this::toPerformanceResponse).toList());
    }

    private Artist toArtist(ArtistCreateRequest request) {
        Artist artist = new Artist();
        artist.setName(request.getName());
        artist.setGenre(request.getGenre());
        artist.setCountry(request.getCountry());
        return artist;
    }

    private Artist toArtist(ArtistUpdateRequest request) {
        Artist artist = new Artist();
        artist.setName(request.getName());
        artist.setGenre(request.getGenre());
        artist.setCountry(request.getCountry());
        return artist;
    }

    private ArtistResponse toArtistResponse(Artist artist) {
        return new ArtistResponse(artist.getId(), artist.getName(), artist.getGenre(), artist.getCountry());
    }

    private PerformanceResponse toPerformanceResponse(Performance performance) {
        return new PerformanceResponse(
                performance.getId(),
                performance.getPerformanceTime(),
                performance.getDurationMinutes()
        );
    }
}
