# Aplikacja Pogodowa - Dokumentacja Techniczna

## Spis treści

1. [Wprowadzenie](#wprowadzenie)
2. [Architektura aplikacji](#architektura-aplikacji)
3. [Warstwa danych](#warstwa-danych)
4. [Warstwa biznesowa](#warstwa-biznesowa)
5. [Warstwa prezentacji](#warstwa-prezentacji)
6. [Integracja z API](#integracja-z-api)
7. [Obsługa lokalizacji](#obsługa-lokalizacji)
8. [Zarządzanie zadaniami w tle](#zarządzanie-zadaniami-w-tle)
9. [Nawigacja](#nawigacja)
10. [Konfiguracja i zależności](#konfiguracja-i-zależności)

### Zrzuty ekranu

<p align="center">
  <img src="pobrane.png" width="280" alt="Ekran 1" />
  <img src="pobrane1.png" width="280" alt="Ekran 2" />
</p>
<p align="center">
  <img src="pobrane2.png" width="280" alt="Ekran 3" />
  <img src="pobrane3.png" width="280" alt="Ekran 4" />
</p>

---

## Wprowadzenie

Aplikacja Pogodowa to natywna aplikacja mobilna dla systemu Android, napisana w języku Kotlin z wykorzystaniem nowoczesnych technologii i wzorców projektowych. Aplikacja umożliwia użytkownikom pobieranie, przechowywanie i zarządzanie danymi pogodowymi z różnych lokalizacji.

### Główne funkcjonalności:

- **Pobieranie danych pogodowych** z zewnętrznego API (Open-Meteo)
- **Przechowywanie danych lokalnie** w bazie danych Room
- **Automatyczne aktualizacje** za pomocą WorkManager
- **Obsługa lokalizacji GPS** z możliwością ręcznego wprowadzania współrzędnych
- **Nowoczesny interfejs użytkownika** zbudowany w Jetpack Compose
- **Architektura MVVM** zapewniająca separację odpowiedzialności

### Wymagania techniczne:

- **Minimalna wersja Android:** API 24 (Android 7.0)
- **Docelowa wersja Android:** API 36
- **Język programowania:** Kotlin
- **Framework UI:** Jetpack Compose
- **Wzorzec architektoniczny:** MVVM (Model-View-ViewModel)

---

## Architektura aplikacji

Aplikacja została zaprojektowana zgodnie z zasadami Clean Architecture i wzorcem MVVM (Model-View-ViewModel), co zapewnia separację odpowiedzialności i ułatwia testowanie oraz utrzymanie kodu.

### Struktura warstwowa:

```
┌─────────────────────────────────────┐
│   Warstwa Prezentacji (UI)          │
│   - Compose Screens                  │
│   - ViewModels                       │
│   - Navigation                       │
└──────────────┬────────────────────────┘
               │
┌──────────────▼────────────────────────┐
│   Warstwa Biznesowa                  │
│   - Repository Pattern               │
│   - Use Cases                        │
└──────────────┬────────────────────────┘
               │
┌──────────────▼────────────────────────┐
│   Warstwa Danych                     │
│   - Room Database                    │
│   - Retrofit API                     │
│   - SharedPreferences                │
└───────────────────────────────────────┘
```

### Główne komponenty:

1. **MainActivity** - Punkt wejścia aplikacji, inicjalizuje zależności i konfiguruje nawigację
2. **ViewModels** - Zarządzają stanem UI i logiką biznesową
3. **Repository** - Warstwa abstrakcji nad źródłami danych
4. **Database** - Lokalne przechowywanie danych za pomocą Room
5. **API Client** - Komunikacja z zewnętrznym API pogodowym
6. **WorkManager** - Automatyczne zadania w tle

---

## Warstwa danych

### Baza danych Room

Aplikacja wykorzystuje Room Database do lokalnego przechowywania danych pogodowych. Room jest biblioteką ORM (Object-Relational Mapping) dla Android, która zapewnia abstrakcję nad SQLite.

#### Model danych - WeatherRecord

```kotlin
@Entity(tableName = "weather_records")
data class WeatherRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val temperature: Double,
    val locationName: String,
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long = System.currentTimeMillis(),
    val note: String = "",
    val description: String = "",
    val humidity: Int = 0,
    val pressure: Int = 0
)
```

**Opis pól:**
- `id` - Unikalny identyfikator rekordu (auto-generowany)
- `temperature` - Temperatura w stopniach Celsjusza
- `locationName` - Nazwa lokalizacji (miasto lub współrzędne)
- `latitude` / `longitude` - Współrzędne geograficzne
- `timestamp` - Znacznik czasu utworzenia rekordu
- `note` - Opcjonalna notatka użytkownika
- `description` - Opis warunków pogodowych
- `humidity` - Wilgotność względna w procentach
- `pressure` - Ciśnienie atmosferyczne w hPa

#### Data Access Object (DAO)

`WeatherDao` definiuje operacje na bazie danych:

- `getAllRecords()` - Pobiera wszystkie rekordy posortowane według czasu (Flow)
- `getRecordById(id)` - Pobiera pojedynczy rekord po ID
- `insertRecord(record)` - Wstawia nowy rekord
- `updateRecord(record)` - Aktualizuje istniejący rekord
- `deleteRecord(record)` - Usuwa rekord
- `deleteRecordById(id)` - Usuwa rekord po ID

**Użycie Flow:**
`getAllRecords()` zwraca `Flow<List<WeatherRecord>>`, co oznacza, że UI automatycznie aktualizuje się przy każdej zmianie w bazie danych. Jest to implementacja reaktywnego programowania, która eliminuje potrzebę ręcznego odświeżania listy.

#### WeatherDatabase

Singleton pattern zapewnia, że istnieje tylko jedna instancja bazy danych w całej aplikacji:

```kotlin
companion object {
    @Volatile
    private var INSTANCE: WeatherDatabase? = null
    
    fun getDatabase(context: Context): WeatherDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(...).build()
            INSTANCE = instance
            instance
        }
    }
}
```

**Zalety tego podejścia:**
- Oszczędność pamięci (jedna instancja)
- Thread-safe (synchronized)
- Lazy initialization (tworzenie przy pierwszym użyciu)

### SharedPreferences

Aplikacja wykorzystuje SharedPreferences do przechowywania prostych ustawień użytkownika:

- `update_interval_minutes` - Interwał automatycznych aktualizacji
- `use_location` - Czy używać lokalizacji GPS
- `custom_location` - Niestandardowa lokalizacja (obecnie nieużywana)

---

## Warstwa biznesowa

### Repository Pattern

`WeatherRepository` implementuje wzorzec Repository, który abstrahuje źródła danych i zapewnia jednolity interfejs dla ViewModel.

#### Główne metody:

1. **fetchWeatherFromApi(latitude, longitude)**
   - Pobiera dane pogodowe z API dla podanych współrzędnych
   - Zwraca `Result<WeatherResponse>` (sealed class z sukcesem/błędem)
   - Obsługuje wyjątki i konwertuje je na Result.failure()

2. **fetchWeatherByCity(cityName)**
   - Obecnie zwraca błąd, ponieważ Open-Meteo nie obsługuje wyszukiwania po nazwie miasta
   - Można rozszerzyć o geocoding API w przyszłości

3. **saveWeatherData(response, locationName, note)**
   - Konwertuje odpowiedź API na model WeatherRecord
   - Zapisuje do bazy danych
   - Automatycznie generuje nazwę lokalizacji z współrzędnych, jeśli nie podano

4. **Operacje CRUD na bazie danych:**
   - `getAllRecords()` - Zwraca Flow z listą wszystkich rekordów
   - `getRecordById(id)` - Pobiera pojedynczy rekord
   - `insertRecord(record)` - Dodaje nowy rekord
   - `updateRecord(record)` - Aktualizuje rekord
   - `deleteRecord(record)` - Usuwa rekord

**Korzyści z Repository Pattern:**
- Separacja logiki biznesowej od szczegółów implementacji
- Łatwe testowanie (można mockować repository)
- Możliwość zmiany źródła danych bez modyfikacji ViewModel
- Centralizacja logiki transformacji danych

### ViewModels

#### WeatherViewModel

Zarządza stanem UI dla ekranów związanych z danymi pogodowymi.

**Stan UI (WeatherUiState):**
```kotlin
data class WeatherUiState(
    val records: List<WeatherRecord> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
```

**Główne funkcje:**
- `fetchWeather(lat, lon, locationName, note)` - Pobiera pogodę dla współrzędnych
- `fetchWeatherByCity(cityName, note)` - Próba pobrania po nazwie miasta
- `updateRecord(record)` - Aktualizuje rekord
- `deleteRecord(record)` - Usuwa rekord
- `clearError()` - Czyści komunikat błędu

**Reaktywność:**
ViewModel automatycznie obserwuje zmiany w bazie danych poprzez Flow z repository. Gdy dane się zmieniają, UI jest automatycznie aktualizowane dzięki `collectAsState()` w Compose.

#### SettingsViewModel

Zarządza ustawieniami aplikacji przechowywanymi w SharedPreferences.

**Stan (SettingsState):**
```kotlin
data class SettingsState(
    val updateIntervalMinutes: Int = 60,
    val useLocation: Boolean = true,
    val customLocation: String = ""
)
```

**Funkcje:**
- `updateInterval(minutes)` - Ustawia interwał aktualizacji
- `setUseLocation(use)` - Włącza/wyłącza użycie GPS
- `setCustomLocation(location)` - Ustawia niestandardową lokalizację

---

## Warstwa prezentacji

### Jetpack Compose

Aplikacja wykorzystuje Jetpack Compose do budowy interfejsu użytkownika. Compose to nowoczesny framework deklaratywny, który pozwala na budowę UI za pomocą funkcji Kotlin.

### Ekrany aplikacji

#### 1. WeatherListScreen

Główny ekran aplikacji wyświetlający listę wszystkich zapisanych rekordów pogodowych.

**Komponenty:**
- `TopAppBar` - Pasek nawigacyjny z tytułem i przyciskiem ustawień
- `FloatingActionButton` - Przycisk do dodawania nowych rekordów
- `LazyColumn` - Lista rekordów (lazy loading dla wydajności)
- `WeatherRecordCard` - Karta pojedynczego rekordu

**Stany UI:**
- **Loading** - Wyświetla CircularProgressIndicator
- **Empty** - Komunikat "Brak rekordów" z instrukcją
- **List** - Lista kart z rekordami

**WeatherRecordCard:**
Każda karta wyświetla:
- Nazwę lokalizacji
- Temperaturę (duży, wyróżniony tekst)
- Opis warunków pogodowych
- Wilgotność i ciśnienie
- Opcjonalną notatkę użytkownika
- Datę i godzinę pomiaru
- Przyciski edycji i usuwania

#### 2. AddEditWeatherScreen

Ekran do dodawania nowych rekordów lub edycji istniejących.

**Tryb dodawania (recordId = -1):**
- Pole na nazwę miasta (opcjonalne)
- Przełącznik "Użyj współrzędnych GPS"
- Jeśli włączone współrzędne:
  - Pola na szerokość i długość geograficzną
  - Przycisk "Pobierz pogodę dla współrzędnych"
- Jeśli wyłączone współrzędne:
  - Przycisk "Pobierz z miasta" (obecnie nie działa)
  - Przycisk GPS (ikona lokalizacji)
- Pole na notatkę

**Tryb edycji (recordId > 0):**
- Wyświetla istniejące dane (tylko do odczytu)
- Pole edycji notatki
- Przycisk "Zapisz zmiany"

**Obsługa lokalizacji:**
- Sprawdza uprawnienia przed użyciem GPS
- Wyświetla komunikat błędu, jeśli nie można pobrać lokalizacji
- Automatycznie pobiera nazwę lokalizacji z współrzędnych (geocoding)

#### 3. SettingsScreen

Ekran ustawień aplikacji.

**Sekcje:**
1. **Automatyczne pobieranie:**
   - Pole na interwał w minutach
   - Przełącznik "Użyj lokalizacji telefonu"
   - Jeśli wyłączone: pole na nazwę miasta
   - Przycisk "Zapisz ustawienia" (uruchamia WorkManager)

**Funkcjonalność:**
- Zapisuje ustawienia w SharedPreferences
- Konfiguruje WorkManager dla automatycznych aktualizacji
- Synchronizuje stan z ViewModel

### Material Design 3

Aplikacja wykorzystuje Material Design 3 (Material You) dla spójnego i nowoczesnego wyglądu:

- **Dynamiczne kolory** (Android 12+) - Dostosowują się do tapety
- **Material 3 komponenty** - Cards, Buttons, TextFields
- **Ciemny motyw** - Automatyczne przełączanie zgodnie z ustawieniami systemu
- **Typography** - Spójne style tekstu

---

## Integracja z API

### Open-Meteo API

Aplikacja wykorzystuje darmowe API Open-Meteo do pobierania danych pogodowych. API nie wymaga klucza autoryzacji i oferuje dane meteorologiczne z całego świata.

#### Endpoint

```
GET https://api.open-meteo.com/v1/forecast
```

#### Parametry zapytania:

- `latitude` - Szerokość geograficzna (wymagane)
- `longitude` - Długość geograficzna (wymagane)
- `current` - Parametry do pobrania (domyślnie: temperature_2m,relative_humidity_2m,surface_pressure,weather_code)
- `timezone` - Strefa czasowa (domyślnie: auto)

#### Przykładowe zapytanie:

```
GET https://api.open-meteo.com/v1/forecast?latitude=52.23&longitude=21.01&current=temperature_2m,relative_humidity_2m,surface_pressure,weather_code&timezone=auto
```

#### Odpowiedź API:

```json
{
  "current": {
    "temperature_2m": 15.5,
    "relative_humidity_2m": 65,
    "surface_pressure": 1013.2,
    "weather_code": 3
  },
  "latitude": 52.23,
  "longitude": 21.01
}
```

### Retrofit Client

Aplikacja wykorzystuje Retrofit do komunikacji HTTP z API.

**Konfiguracja:**
```kotlin
object RetrofitClient {
    private const val BASE_URL = "https://api.open-meteo.com/v1/"
    
    val api: WeatherApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WeatherApi::class.java)
    }
}
```

**Interfejs API:**
```kotlin
interface WeatherApi {
    @GET("forecast")
    suspend fun getCurrentWeather(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "...",
        @Query("timezone") timezone: String = "auto"
    ): WeatherResponse
}
```

**Korzyści z Retrofit:**
- Type-safe API calls
- Automatyczna serializacja/deserializacja JSON
- Obsługa coroutines (suspend functions)
- Łatwa konfiguracja i rozszerzanie

### Konwersja kodów pogody

API zwraca numeryczne kody warunków pogodowych (WMO Weather Interpretation Codes). Aplikacja konwertuje je na czytelne opisy w języku polskim:

```kotlin
fun getWeatherDescription(code: Int): String {
    return when (code) {
        0 -> "Czyste niebo"
        1, 2, 3 -> "Częściowo zachmurzone"
        45, 48 -> "Mgła"
        // ... więcej kodów
        else -> "Nieznana pogoda"
    }
}
```

**Przykładowe kody:**
- 0 - Czyste niebo
- 1-3 - Częściowo zachmurzone
- 45, 48 - Mgła
- 61-65 - Deszcz
- 71-75 - Śnieg
- 95 - Burza
- 96, 99 - Burza z gradem

---

## Obsługa lokalizacji

### LocationHelper

Klasa pomocnicza do zarządzania lokalizacją GPS wykorzystuje Google Play Services Location API.

#### Metody:

1. **hasLocationPermission()**
   - Sprawdza, czy aplikacja ma uprawnienia do lokalizacji
   - Akceptuje zarówno FINE_LOCATION jak i COARSE_LOCATION

2. **getCurrentLocation()**
   - Inteligentne pobieranie lokalizacji z wieloma fallbackami:
   
   **Strategia pobierania:**
   1. Próbuje pobrać ostatnią znaną lokalizację (szybkie, nie wymaga GPS)
   2. Jeśli ostatnia lokalizacja jest świeższa niż 1 minuta - używa jej
   3. Jeśli nie, próbuje pobrać aktualną lokalizację z GPS
   4. Jeśli GPS nie działa, używa ostatniej znanej lokalizacji jako fallback
   
   **Zalety tego podejścia:**
   - Szybkie działanie (używa cache)
   - Działa nawet gdy GPS jest wyłączony
   - Oszczędność baterii (nie zawsze włącza GPS)
   - Niezawodność (zawsze zwraca jakąś lokalizację, jeśli była wcześniej)

3. **getLocationName(latitude, longitude)**
   - Geocoding - konwertuje współrzędne na nazwę adresu
   - Wykorzystuje Android Geocoder
   - Zwraca współrzędne jako fallback, jeśli geocoding nie działa

### Uprawnienia

Aplikacja wymaga następujących uprawnień (zadeklarowanych w AndroidManifest.xml):

```xml
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
```

**Runtime permissions:**
- Android 6.0+ wymaga dynamicznego żądania uprawnień
- Aplikacja wykorzystuje Accompanist Permissions do obsługi uprawnień w Compose
- Użytkownik musi wyrazić zgodę przed użyciem GPS

### Ręczne wprowadzanie współrzędnych

Aplikacja oferuje możliwość ręcznego wprowadzenia współrzędnych geograficznych:

- Przełącznik "Użyj współrzędnych GPS" w ekranie dodawania
- Pola na szerokość (-90 do 90) i długość (-180 do 180)
- Walidacja wprowadzonych wartości
- Przycisk do pobrania danych dla podanych współrzędnych

**Zastosowania:**
- Gdy GPS nie działa
- Dla lokalizacji, które nie są dostępne przez GPS
- Do testowania aplikacji
- Dla precyzyjnego określenia lokalizacji

---

## Zarządzanie zadaniami w tle

### WorkManager

Aplikacja wykorzystuje WorkManager do automatycznego pobierania danych pogodowych w tle w określonych interwałach.

#### WeatherWorker

Klasa dziedzicząca po `CoroutineWorker` wykonuje zadania w tle:

**Proces:**
1. Pobiera ustawienia z SharedPreferences
2. Sprawdza, czy używać lokalizacji GPS
3. Jeśli tak:
   - Sprawdza uprawnienia
   - Pobiera lokalizację
   - Pobiera dane pogodowe z API
   - Zapisuje do bazy danych
4. Zwraca Result.success() lub Result.retry() w przypadku błędu

**Obsługa błędów:**
- W przypadku błędu zwraca `Result.retry()` - WorkManager automatycznie ponowi próbę
- WorkManager ma wbudowane mechanizmy backoff (opóźnienia między próbami)

#### WorkManagerHelper

Klasa pomocnicza do zarządzania zadaniami WorkManager:

**scheduleWeatherUpdates(context, intervalMinutes)**
- Tworzy PeriodicWorkRequest z określonym interwałem
- Minimalny interwał: 15 minut (ograniczenie Android)
- Używa `enqueueUniquePeriodicWork` aby uniknąć duplikatów

**cancelWeatherUpdates(context)**
- Anuluje wszystkie zaplanowane aktualizacje

**Konfiguracja:**
```kotlin
val workRequest = PeriodicWorkRequestBuilder<WeatherWorker>(
    intervalMinutes.toLong(),
    TimeUnit.MINUTES,
    15,  // Minimalny interwał
    TimeUnit.MINUTES
).build()
```

**Zalety WorkManager:**
- Działa nawet gdy aplikacja jest zamknięta
- Automatycznie dostosowuje się do stanu baterii
- Respektuje doze mode (tryb oszczędzania energii)
- Gwarantuje wykonanie zadania (z opóźnieniami jeśli potrzeba)

---

## Nawigacja

### Jetpack Navigation Compose

Aplikacja wykorzystuje Navigation Compose do zarządzania nawigacją między ekranami.

#### Definicja ekranów:

```kotlin
sealed class Screen(val route: String) {
    object WeatherList : Screen("weather_list")
    object AddEditWeather : Screen("add_edit_weather/{recordId}") {
        fun createRoute(recordId: Long = -1) = "add_edit_weather/$recordId"
    }
    object Settings : Screen("settings")
}
```

**Ekrany:**
1. **WeatherList** - Lista rekordów (ekran startowy)
2. **AddEditWeather** - Dodawanie/edycja (z parametrem recordId)
3. **Settings** - Ustawienia aplikacji

#### Konfiguracja w MainActivity:

```kotlin
NavHost(
    navController = rememberNavController(),
    startDestination = Screen.WeatherList.route
) {
    composable(Screen.WeatherList.route) { ... }
    composable(Screen.AddEditWeather.route) { ... }
    composable(Screen.Settings.route) { ... }
}
```

**Nawigacja:**
- `navController.navigate(route)` - Przejście do ekranu
- `navController.popBackStack()` - Powrót do poprzedniego ekranu
- Parametry przekazywane przez route (np. recordId)

**Zalety Navigation Compose:**
- Type-safe navigation
- Automatyczne zarządzanie back stack
- Łatwa integracja z Compose
- Obsługa deep linking

---

## Konfiguracja i zależności

### Główne biblioteki:

#### UI i Framework:
- **Jetpack Compose** - Nowoczesny framework UI
- **Material 3** - System design Google
- **Navigation Compose** - Nawigacja między ekranami
- **Accompanist Permissions** - Obsługa uprawnień w Compose

#### Architektura:
- **ViewModel** - Zarządzanie stanem UI
- **LiveData/Flow** - Reaktywne strumienie danych
- **Coroutines** - Asynchroniczne operacje

#### Baza danych:
- **Room** - ORM dla SQLite
- **KSP (Kotlin Symbol Processing)** - Kompilacja Room

#### Sieć:
- **Retrofit** - HTTP client
- **Gson** - Serializacja JSON

#### Lokalizacja:
- **Google Play Services Location** - API lokalizacji
- **Coroutines Play Services** - Integracja z coroutines

#### Zadania w tle:
- **WorkManager** - Zarządzanie zadaniami w tle

### Konfiguracja Gradle:

**Wersje (libs.versions.toml):**
- AGP: 9.0.0
- Kotlin: 2.0.21
- Compose BOM: 2024.09.00
- Room: 2.7.0
- Retrofit: 2.9.0
- WorkManager: 2.9.0
- Navigation: 2.7.6

**Pluginy:**
- `com.android.application`
- `org.jetbrains.kotlin.plugin.compose`
- `com.google.devtools.ksp`

### Struktura projektu:

```
app/src/main/java/com/example/studiaprojekt/
├── data/
│   ├── api/              # Retrofit i modele API
│   ├── database/          # Room Database i DAO
│   ├── model/             # Modele danych
│   └── repository/        # Repository pattern
├── ui/
│   ├── navigation/        # Definicje ekranów
│   ├── screens/           # Ekrany Compose
│   ├── theme/             # Kolory i typografia
│   └── viewmodel/         # ViewModels
├── util/                  # Klasy pomocnicze
├── work/                  # WorkManager workers
└── MainActivity.kt        # Punkt wejścia
```

### Wymagania systemowe:

- **Min SDK:** 24 (Android 7.0 Nougat)
- **Target SDK:** 36
- **Compile SDK:** 36
- **Java:** 11
- **Kotlin:** 2.0.21

### Uprawnienia:

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
```

---

## Podsumowanie

Aplikacja Pogodowa to kompleksowa aplikacja mobilna wykorzystująca nowoczesne technologie Android. Architektura oparta na MVVM zapewnia separację odpowiedzialności, co ułatwia testowanie i utrzymanie. Wykorzystanie Jetpack Compose zapewnia nowoczesny i responsywny interfejs użytkownika, podczas gdy Room Database i WorkManager gwarantują niezawodne przechowywanie danych i automatyczne aktualizacje w tle.

Kluczowe cechy aplikacji:
- ✅ Nowoczesna architektura MVVM
- ✅ Reaktywne programowanie z Flow
- ✅ Lokalne przechowywanie danych
- ✅ Automatyczne aktualizacje w tle
- ✅ Inteligentna obsługa lokalizacji
- ✅ Material Design 3
- ✅ Type-safe navigation
- ✅ Obsługa błędów i edge cases

Aplikacja jest gotowa do dalszego rozwoju i może być łatwo rozszerzona o dodatkowe funkcjonalności, takie jak geocoding API, prognozy długoterminowe, wykresy pogodowe czy powiadomienia.
