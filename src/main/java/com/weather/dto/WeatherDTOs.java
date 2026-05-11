package com.weather.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class WeatherDTOs {

    @Getter
    @Builder
    public static class WeatherResponse {
        private String city;
        private String country;
        private Integer temperature;
        private Integer feelsLike;
        private Integer tempMin;
        private Integer tempMax;
        private Integer humidity;
        private Integer pressure;
        private String description;
        private String icon;
        private Double windSpeed;
        private Integer windDeg;
        private Double visibility;
        private Integer clouds;
        private Long sunrise;
        private Long sunset;
        private Double lat;
        private Double lon;
        private Long timestamp;
    }

    @Getter
    @Builder
    public static class HistoryDTO {
        private Long id;
        private String cityName;
        private String countryCode;
        private BigDecimal temperature;
        private String description;
        private Integer humidity;
        private BigDecimal windSpeed;
        private LocalDateTime searchedAt;
    }

    @Getter
    @Setter
    public static class FavoriteCityRequest {
        @NotBlank(message = "Nome da cidade obrigatório")
        private String cityName;
        private String countryCode;
        private BigDecimal lat;
        private BigDecimal lon;
    }

    @Getter
    @Builder
    public static class FavoriteCityDTO {
        private Long id;
        private String cityName;
        private String countryCode;
        private BigDecimal lat;
        private BigDecimal lon;
        private LocalDateTime createdAt;
    }

    @Getter
    @Builder
    public static class ApiResponse<T> {
        private boolean success;
        private String message;
        private T data;

        public static <T> ApiResponse<T> ok(T data, String message) {
            return ApiResponse.<T>builder()
                    .success(true).message(message).data(data).build();
        }

        public static <T> ApiResponse<T> ok(T data) {
            return ok(data, "Sucesso");
        }

        public static <T> ApiResponse<T> error(String message) {
            return ApiResponse.<T>builder()
                    .success(false).message(message).build();
        }
    }
}