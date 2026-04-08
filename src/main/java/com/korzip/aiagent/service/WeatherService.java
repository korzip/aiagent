package com.korzip.aiagent.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;
import java.util.Locale;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class WeatherService {

    private final RestClient restClient;

    public WeatherService(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.build();
    }

    @Tool(description = "Get the current weather for a city. Use this for weather, temperature, rain, forecast, wind, or outside conditions.")
    public String getCurrentWeather(
            @ToolParam(description = "City name such as Seoul, Busan, Tokyo, New York, or London") String cityName
    ) {
        if (cityName == null || cityName.isBlank()) {
            throw new IllegalArgumentException("cityName must not be blank.");
        }

        try {
            GeocodingResponse geocodingResponse = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .scheme("https")
                            .host("geocoding-api.open-meteo.com")
                            .path("/v1/search")
                            .queryParam("name", cityName)
                            .queryParam("count", 1)
                            .queryParam("language", "ko")
                            .queryParam("format", "json")
                            .build())
                    .retrieve()
                    .body(GeocodingResponse.class);

            Location location = extractLocation(cityName, geocodingResponse);

            ForecastResponse forecastResponse = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .scheme("https")
                            .host("api.open-meteo.com")
                            .path("/v1/forecast")
                            .queryParam("latitude", location.latitude())
                            .queryParam("longitude", location.longitude())
                            .queryParam("current", "temperature_2m,apparent_temperature,weather_code,wind_speed_10m")
                            .queryParam("timezone", "auto")
                            .build())
                    .retrieve()
                    .body(ForecastResponse.class);

            CurrentWeather currentWeather = extractCurrentWeather(location.name(), forecastResponse);
            return formatWeather(location, currentWeather);
        }
        catch (RestClientException exception) {
            throw new IllegalStateException("Failed to retrieve weather data from Open-Meteo.", exception);
        }
    }

    private Location extractLocation(String cityName, GeocodingResponse response) {
        if (response == null || response.results() == null || response.results().isEmpty()) {
            throw new IllegalArgumentException("No location found for city: " + cityName);
        }
        return response.results().getFirst();
    }

    private CurrentWeather extractCurrentWeather(String cityName, ForecastResponse response) {
        if (response == null || response.current() == null) {
            throw new IllegalStateException("No current weather data was returned for city: " + cityName);
        }
        return response.current();
    }

    private String formatWeather(Location location, CurrentWeather currentWeather) {
        String admin = location.admin1() == null || location.admin1().isBlank() ? "" : ", " + location.admin1();
        return String.format(
                Locale.ROOT,
                "%s%s, %s 현재 날씨: %s, 기온 %.1f°C, 체감 %.1f°C, 풍속 %.1f km/h, 기준 시각 %s",
                location.name(),
                admin,
                location.country(),
                describeWeatherCode(currentWeather.weather_code()),
                currentWeather.temperature_2m(),
                currentWeather.apparent_temperature(),
                currentWeather.wind_speed_10m(),
                currentWeather.time()
        );
    }

    String describeWeatherCode(int code) {
        return switch (code) {
            case 0 -> "맑음";
            case 1 -> "대체로 맑음";
            case 2 -> "부분적으로 흐림";
            case 3 -> "흐림";
            case 45, 48 -> "안개";
            case 51, 53, 55 -> "이슬비";
            case 56, 57 -> "어는 이슬비";
            case 61, 63, 65 -> "비";
            case 66, 67 -> "어는 비";
            case 71, 73, 75, 77 -> "눈";
            case 80, 81, 82 -> "소나기";
            case 85, 86 -> "눈 소나기";
            case 95 -> "뇌우";
            case 96, 99 -> "우박 동반 뇌우";
            default -> "알 수 없는 날씨";
        };
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record GeocodingResponse(List<Location> results) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Location(
            String name,
            double latitude,
            double longitude,
            String country,
            String admin1
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record ForecastResponse(CurrentWeather current) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record CurrentWeather(
            String time,
            double temperature_2m,
            double apparent_temperature,
            int weather_code,
            double wind_speed_10m
    ) {
    }
}
