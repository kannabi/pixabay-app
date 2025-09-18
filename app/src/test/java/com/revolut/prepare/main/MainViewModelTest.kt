package com.revolut.prepare.main

//import com.revolut.prepare.main.ui.MainViewModel
//import kotlinx.coroutines.Dispatchers
//import kotlinx.coroutines.ExperimentalCoroutinesApi
//import kotlinx.coroutines.test.StandardTestDispatcher
//import kotlinx.coroutines.test.TestDispatcher
//import kotlinx.coroutines.test.runTest
//import kotlinx.coroutines.test.setMain
//import org.junit.Test
//import org.mockito.kotlin.doReturn
//import org.mockito.kotlin.mock
//import java.time.LocalDate

//class MainViewModelTest {

//    private val currentWeatherEntity = WeatherForecastEntity(
//        location = "Belgrade",
//        temperature = 36.0,
//        feelsLike = 40.0,
//        condition = "Clear",
//        windSpeed = 3.0,
//        windDirection = "NE",
//        dayForecasts = listOf(
//            DayForecast(
//                date = LocalDate.parse("2025-08-12"),
//                averageTemperature = 36.0,
//                maxTemperature = 40.0,
//                minTemperature = 28.0
//            ),
//            DayForecast(
//                date = LocalDate.parse("2025-08-12"),
//                averageTemperature = 36.0,
//                maxTemperature = 40.0,
//                minTemperature = 28.0
//            ),
//            DayForecast(
//                date = LocalDate.parse("2025-08-12"),
//                averageTemperature = 36.0,
//                maxTemperature = 40.0,
//                minTemperature = 28.0
//            ),
//            DayForecast(
//                date = LocalDate.parse("2025-08-12"),
//                averageTemperature = 36.0,
//                maxTemperature = 40.0,
//                minTemperature = 28.0
//            ),
//            DayForecast(
//                date = LocalDate.parse("2025-08-12"),
//                averageTemperature = 36.0,
//                maxTemperature = 40.0,
//                minTemperature = 28.0
//            )
//        )
//    )
//    @OptIn(ExperimentalCoroutinesApi::class)
//    @Test
//    fun `testFirstLoading`() = runTest {
//        val mockCurrentWeatherUseCase = mock<CurrentWeatherUseCase> {
//            onBlocking { getForecastForCurrentLocation() } doReturn currentWeatherEntity
//        }
//        Dispatchers.setMain(StandardTestDispatcher())
//
////        MainViewModel(mockCurrentWeatherUseCase).
//    }
//}