package com.revolut.prepare.main

import java.time.LocalDate

class TestCurrentWeatherUseCase: CurrentWeatherUseCase {

    val currentWeatherEntity = WeatherForecastEntity(
        location = "Belgrade",
        temperature = 36.0,
        feelsLike = 40.0,
        condition = "Clear",
        windSpeed = 3.0,
        windDirection = "NE",
        dayForecasts = listOf(
            DayForecast(
                date = LocalDate.parse("2025-08-12"),
                averageTemperature = 36.0,
                maxTemperature = 40.0,
                minTemperature = 28.0
            ),
            DayForecast(
                date = LocalDate.parse("2025-08-12"),
                averageTemperature = 36.0,
                maxTemperature = 40.0,
                minTemperature = 28.0
            ),
            DayForecast(
                date = LocalDate.parse("2025-08-12"),
                averageTemperature = 36.0,
                maxTemperature = 40.0,
                minTemperature = 28.0
            ),
            DayForecast(
                date = LocalDate.parse("2025-08-12"),
                averageTemperature = 36.0,
                maxTemperature = 40.0,
                minTemperature = 28.0
            ),
            DayForecast(
                date = LocalDate.parse("2025-08-12"),
                averageTemperature = 36.0,
                maxTemperature = 40.0,
                minTemperature = 28.0
            )
        )
    )

    override suspend fun getForecastForCurrentLocation(): WeatherForecastEntity {
        TODO("Not yet implemented")
    }

    override suspend fun getWeatherDayForecastByHours(date: LocalDate): List<DayForecastHour> {
        TODO("Not yet implemented")
    }

}