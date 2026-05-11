package com.weather.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.weather.dto.WeatherDTOs.WeatherResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Service
@RequiredArgsConstructor
public class WeatherApiService {

    @Value("${app.weather.api-key}")
    private String apiKey;

    @Value("${app.weather.base-url}")
    private String baseUrl;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    /** Meteorologia actual por nome de cidade */
    public WeatherResponse getCurrentWeather(String city, String lang) {
        String url = UriComponentsBuilder.fromHttpUrl(baseUrl + "/weather")
                .queryParam("q", city)
                .queryParam("appid", apiKey)
                .queryParam("units", "metric")
                .queryParam("lang", lang)
                .toUriString();

        String raw = restTemplate.getForObject(url, String.class);
        return parseWeatherResponse(raw);
    }

    /** Meteorologia actual por coordenadas (geolocalização) */
    public WeatherResponse getCurrentByCoords(double lat, double lon, String lang) {
        String url = UriComponentsBuilder.fromHttpUrl(baseUrl + "/weather")
                .queryParam("lat", lat)
                .queryParam("lon", lon)
                .queryParam("appid", apiKey)
                .queryParam("units", "metric")
                .queryParam("lang", lang)
                .toUriString();

        String raw = restTemplate.getForObject(url, String.class);
        return parseWeatherResponse(raw);
    }

    /** Previsão de 5 dias (40 registos a cada 3h) */
    public JsonNode getForecast(String city, String lang) {
        String url = UriComponentsBuilder.fromHttpUrl(baseUrl + "/forecast")
                .queryParam("q", city)
                .queryParam("appid", apiKey)
                .queryParam("units", "metric")
                .queryParam("lang", lang)
                .queryParam("cnt", 40)
                .toUriString();

        String raw = restTemplate.getForObject(url, String.class);
        try {
            return objectMapper.readTree(raw);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao processar previsão", e);
        }
    }

    /** Converte JSON da API para WeatherResponse */
    private WeatherResponse parseWeatherResponse(String json) {
        try {
            JsonNode root = objectMapper.readTree(json);

            // Verificar erro da API
            if (root.has("cod") && !root.get("cod").asText().equals("200")) {
                String msg = root.has("message") ? root.get("message").asText() : "Cidade não encontrada";
                throw new RuntimeException(msg);
            }

            JsonNode main    = root.get("main");
            JsonNode wind    = root.get("wind");
            JsonNode weather = root.get("weather").get(0);
            JsonNode sys     = root.get("sys");
            JsonNode coord   = root.get("coord");

            return WeatherResponse.builder()
                    .city(root.get("name").asText())
                    .country(sys.get("country").asText())
                    .temperature((int) Math.round(main.get("temp").asDouble()))
                    .feelsLike((int) Math.round(main.get("feels_like").asDouble()))
                    .tempMin((int) Math.round(main.get("temp_min").asDouble()))
                    .tempMax((int) Math.round(main.get("temp_max").asDouble()))
                    .humidity(main.get("humidity").asInt())
                    .pressure(main.get("pressure").asInt())
                    .description(weather.get("description").asText())
                    .icon(weather.get("icon").asText())
                    .windSpeed(wind.get("speed").asDouble())
                    .windDeg(wind.has("deg") ? wind.get("deg").asInt() : 0)
                    .visibility(root.has("visibility") ? root.get("visibility").asDouble() / 1000 : 0.0)
                    .clouds(root.get("clouds").get("all").asInt())
                    .sunrise(sys.get("sunrise").asLong())
                    .sunset(sys.get("sunset").asLong())
                    .lat(coord.get("lat").asDouble())
                    .lon(coord.get("lon").asDouble())
                    .timestamp(root.get("dt").asLong())
                    .build();

        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Erro ao processar dados meteorológicos", e);
        }
    }
}