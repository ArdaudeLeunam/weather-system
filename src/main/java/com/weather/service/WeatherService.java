package com.weather.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.weather.dto.WeatherDTOs.*;
import com.weather.model.*;
import com.weather.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WeatherService {

    private final WeatherApiService weatherApiService;
    private final SearchHistoryRepository historyRepository;
    private final FavoriteCityRepository favoriteCityRepository;
    private final UserRepository userRepository;

    /** Pesquisa meteorologia e guarda no histórico */
    @Transactional
    public WeatherResponse searchAndSave(String city, String lang, Long userId) {
        WeatherResponse data = weatherApiService.getCurrentWeather(city, lang);
        saveHistory(data, userId);
        return data;
    }

    /** Pesquisa por coordenadas GPS */
    @Transactional
    public WeatherResponse searchByCoords(double lat, double lon, String lang, Long userId) {
        WeatherResponse data = weatherApiService.getCurrentByCoords(lat, lon, lang);
        saveHistory(data, userId);
        return data;
    }

    /** Previsão 5 dias */
    public JsonNode getForecast(String city, String lang) {
        return weatherApiService.getForecast(city, lang);
    }

    // ---- Histórico ----
    public List<HistoryDTO> getHistory(Long userId) {
        User user = getUser(userId);
        return historyRepository.findTop20ByUserOrderBySearchedAtDesc(user)
                .stream().map(this::toHistoryDTO).collect(Collectors.toList());
    }

    public List<HistoryDTO> getFullHistory(Long userId) {
        User user = getUser(userId);
        return historyRepository.findByUserOrderBySearchedAtDesc(user)
                .stream().map(this::toHistoryDTO).collect(Collectors.toList());
    }

    @Transactional
    public void clearHistory(Long userId) {
        historyRepository.deleteAllByUser(getUser(userId));
    }

    // ---- Favoritos ----
    public List<FavoriteCityDTO> getFavorites(Long userId) {
        User user = getUser(userId);
        return favoriteCityRepository.findByUserOrderByCreatedAtDesc(user)
                .stream().map(this::toFavDTO).collect(Collectors.toList());
    }

    @Transactional
    public FavoriteCityDTO addFavorite(FavoriteCityRequest request, Long userId) {
        User user = getUser(userId);
        if (favoriteCityRepository.existsByUserAndCityNameAndCountryCode(
                user, request.getCityName(), request.getCountryCode())) {
            throw new IllegalArgumentException("Cidade já está nos favoritos");
        }
        FavoriteCity fav = FavoriteCity.builder()
                .user(user)
                .cityName(request.getCityName())
                .countryCode(request.getCountryCode())
                .lat(request.getLat())
                .lon(request.getLon())
                .build();
        return toFavDTO(favoriteCityRepository.save(fav));
    }

    @Transactional
    public void removeFavorite(Long cityId, Long userId) {
        User user = getUser(userId);
        FavoriteCity fav = favoriteCityRepository.findByIdAndUser(cityId, user)
                .orElseThrow(() -> new RuntimeException("Favorito não encontrado"));
        favoriteCityRepository.delete(fav);
    }

    // ---- helpers ----
    private void saveHistory(WeatherResponse data, Long userId) {
        User user = getUser(userId);
        SearchHistory history = SearchHistory.builder()
                .user(user)
                .cityName(data.getCity())
                .countryCode(data.getCountry())
                .temperature(data.getTemperature() != null ? BigDecimal.valueOf(data.getTemperature()) : null)
                .description(data.getDescription())
                .humidity(data.getHumidity())
                .windSpeed(data.getWindSpeed() != null ? BigDecimal.valueOf(data.getWindSpeed()) : null)
                .build();
        historyRepository.save(history);
    }

    private User getUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilizador não encontrado"));
    }

    private HistoryDTO toHistoryDTO(SearchHistory h) {
        return HistoryDTO.builder()
                .id(h.getId())
                .cityName(h.getCityName())
                .countryCode(h.getCountryCode())
                .temperature(h.getTemperature())
                .description(h.getDescription())
                .humidity(h.getHumidity())
                .windSpeed(h.getWindSpeed())
                .searchedAt(h.getSearchedAt())
                .build();
    }

    private FavoriteCityDTO toFavDTO(FavoriteCity f) {
        return FavoriteCityDTO.builder()
                .id(f.getId())
                .cityName(f.getCityName())
                .countryCode(f.getCountryCode())
                .lat(f.getLat())
                .lon(f.getLon())
                .createdAt(f.getCreatedAt())
                .build();
    }
}