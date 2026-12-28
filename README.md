# SwimFit

Aplikacja mobilna na system Android wspierająca planowanie, monitorowanie i analizę treningów pływackich. Projekt wykonany w języku Kotlin z wykorzystaniem Jetpack Compose oraz Material 3.

## Funkcjonalności

- **Start (Dashboard):** podsumowanie liczby treningów, łącznego dystansu, czasu pływania i spalonych kalorii, podgląd ostatniej sesji oraz szybkie dodawanie treningu ręcznie.
- **Plany treningowe:** gotowe plany podzielone według poziomu trudności (*Początkujący*, *Średniozaawansowany*, *Zaawansowany*) z rozwijanymi krokami, możliwością szybkiego oznaczenia jako wykonane oraz poradnikiem stylów pływania.
- **Stoper treningowy:** pomiar czasu na żywo, wybór stylu i długości basenu (25 m / 50 m), licznik przepłyniętych długości z międzyczasami oraz bezpośredni zapis sesji.
- **Historia treningów:** pełna lista zapisanych treningów z filtrowaniem według stylu, obliczaniem średniego tempa na 100 m oraz usuwaniem wpisów z potwierdzeniem.
- **Zapis offline:** trwałe przechowywanie danych lokalnie w pamięci urządzenia (`SharedPreferences` + JSON).

## Technologie

- Kotlin
- Jetpack Compose & Material 3
- Coroutines (`LaunchedEffect`)
- SharedPreferences (serializacja JSON)

## Struktura projektu

- `MainActivity.kt` – główna aktywność, nawigacja dolna (4 zakładki) i zarządzanie stanem.
- `SwimData.kt` – modele danych (`SwimWorkout`, `TrainingPlan`), kalkulator kalorii i repozytorium offline.
- `StartScreen.kt` – ekran główny ze statystykami i oknem dodawania treningu.
- `PlansScreen.kt` – gotowe plany treningowe i poradnik stylów.
- `StopwatchScreen.kt` – stoper z licznikiem basenów i zapisem sesji.
- `HistoryScreen.kt` – lista treningów z filtrami, tempem i usuwaniem.