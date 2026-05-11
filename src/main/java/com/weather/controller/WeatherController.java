package com.weather.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.weather.dto.WeatherDTOs.*;
import com.weather.model.User;
import com.weather.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/weather")
@RequiredArgsConstructor
public class WeatherController {

    private final WeatherService weatherService;
    private final ExportService exportService;

    // ---- Pesquisa ----

    /** GET /api/weather/current?city=Lisboa&lang=pt */
    @GetMapping("/current")
    public ResponseEntity<ApiResponse<WeatherResponse>> current(
            @RequestParam String city,
            @RequestParam(defaultValue = "pt") String lang,
            @AuthenticationPrincipal User user) {

        WeatherResponse data = weatherService.searchAndSave(city, lang, user.getId());
        return ResponseEntity.ok(ApiResponse.ok(data));
    }

    /** GET /api/weather/coords?lat=38.7&lon=-9.1&lang=pt */
    @GetMapping("/coords")
    public ResponseEntity<ApiResponse<WeatherResponse>> byCoords(
            @RequestParam double lat,
            @RequestParam double lon,
            @RequestParam(defaultValue = "pt") String lang,
            @AuthenticationPrincipal User user) {

        WeatherResponse data = weatherService.searchByCoords(lat, lon, lang, user.getId());
        return ResponseEntity.ok(ApiResponse.ok(data));
    }

    /** GET /api/weather/forecast?city=Lisboa&lang=pt */
    @GetMapping("/forecast")
    public ResponseEntity<ApiResponse<JsonNode>> forecast(
            @RequestParam String city,
            @RequestParam(defaultValue = "pt") String lang,
            @AuthenticationPrincipal User user) {

        JsonNode data = weatherService.getForecast(city, lang);
        return ResponseEntity.ok(ApiResponse.ok(data));
    }

    // ---- Histórico ----

    /** GET /api/weather/history */
    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<HistoryDTO>>> history(
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.ok(weatherService.getHistory(user.getId())));
    }

    /** DELETE /api/weather/history */
    @DeleteMapping("/history")
    public ResponseEntity<ApiResponse<Void>> clearHistory(
            @AuthenticationPrincipal User user) {
        weatherService.clearHistory(user.getId());
        return ResponseEntity.ok(ApiResponse.ok(null, "Histórico limpo"));
    }

    // ---- Favoritos ----

    /** GET /api/weather/favorites */
    @GetMapping("/favorites")
    public ResponseEntity<ApiResponse<List<FavoriteCityDTO>>> favorites(
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.ok(weatherService.getFavorites(user.getId())));
    }

    /** POST /api/weather/favorites */
    @PostMapping("/favorites")
    public ResponseEntity<ApiResponse<FavoriteCityDTO>> addFavorite(
            @Valid @RequestBody FavoriteCityRequest request,
            @AuthenticationPrincipal User user) {

        FavoriteCityDTO dto = weatherService.addFavorite(request, user.getId());
        return ResponseEntity.status(201).body(ApiResponse.ok(dto, "Cidade adicionada aos favoritos"));
    }

    /** DELETE /api/weather/favorites/{id} */
    @DeleteMapping("/favorites/{id}")
    public ResponseEntity<ApiResponse<Void>> removeFavorite(
            @PathVariable Long id,
            @AuthenticationPrincipal User user) {
        weatherService.removeFavorite(id, user.getId());
        return ResponseEntity.ok(ApiResponse.ok(null, "Cidade removida dos favoritos"));
    }

    // ---- Exportação ----

    /** GET /api/weather/export/csv */
    @GetMapping("/export/csv")
    public ResponseEntity<byte[]> exportCsv(@AuthenticationPrincipal User user) throws Exception {
        List<HistoryDTO> history = weatherService.getFullHistory(user.getId());
        byte[] csv = exportService.exportHistoryToCsv(history);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"historico_" +
                        java.time.LocalDate.now() + ".csv\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csv);
    }

    /** GET /api/weather/export/pdf?city=Lisboa */
    @GetMapping("/export/pdf")
    public ResponseEntity<byte[]> exportPdf(
            @RequestParam(required = false) String city,
            @RequestParam(defaultValue = "pt") String lang,
            @AuthenticationPrincipal User user) throws Exception {

        WeatherResponse current = null;
        if (city != null && !city.isBlank()) {
            current = weatherService.searchAndSave(city, lang, user.getId());
        }

        List<HistoryDTO> history = weatherService.getFullHistory(user.getId());
        byte[] pdf = exportService.exportWeatherToPdf(current, history, user.getName());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"relatorio_" +
                        java.time.LocalDate.now() + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}