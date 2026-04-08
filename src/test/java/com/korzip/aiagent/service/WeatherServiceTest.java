package com.korzip.aiagent.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class WeatherServiceTest {

    private RestClient.Builder restClientBuilder;
    private MockRestServiceServer server;
    private WeatherService weatherService;

    @BeforeEach
    void setUp() {
        restClientBuilder = RestClient.builder();
        server = MockRestServiceServer.bindTo(restClientBuilder).build();
        weatherService = new WeatherService(restClientBuilder);
    }

    @Test
    void shouldReturnFormattedCurrentWeather() {
        server.expect(requestTo(containsString("geocoding-api.open-meteo.com/v1/search")))
                .andRespond(withSuccess("""
                        {
                          "results": [
                            {
                              "name": "Seoul",
                              "latitude": 37.5665,
                              "longitude": 126.9780,
                              "country": "South Korea",
                              "admin1": "Seoul"
                            }
                          ]
                        }
                        """, MediaType.APPLICATION_JSON));

        server.expect(requestTo(containsString("api.open-meteo.com/v1/forecast")))
                .andRespond(withSuccess("""
                        {
                          "current": {
                            "time": "2026-04-09T10:00",
                            "temperature_2m": 18.5,
                            "apparent_temperature": 17.9,
                            "weather_code": 3,
                            "wind_speed_10m": 9.2
                          }
                        }
                        """, MediaType.APPLICATION_JSON));

        String result = weatherService.getCurrentWeather("Seoul");

        assertThat(result).contains("Seoul, Seoul, South Korea");
        assertThat(result).contains("흐림");
        assertThat(result).contains("18.5");
        assertThat(result).contains("17.9");
        assertThat(result).contains("9.2");
        server.verify();
    }

    @Test
    void shouldFailWhenCityCannotBeResolved() {
        server.expect(requestTo(containsString("geocoding-api.open-meteo.com/v1/search")))
                .andRespond(withSuccess("""
                        { "results": [] }
                        """, MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> weatherService.getCurrentWeather("UnknownCity"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("No location found");
    }
}
