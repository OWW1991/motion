# Motion Planner - Android

Aplikacja mobilna na Androida inspirowana [Motion](https://www.usemotion.com/), z automatycznym planowaniem kalendarza i synchronizacją Google Calendar.

## Funkcje

- **Logowanie przez Google** z dostepem do Google Calendar API
- **Synchronizacja wielu kalendarzy** z jednego konta Google
- **Lista zadan** z priorytetem (wysoki/sredni/niski), szacowanym czasem i terminem
- **Automatyczne planowanie** - aplikacja wstawia zadania do kalendarza w wolne sloty
- **Widok dzienny** - harmonogram na dzis ze wszystkimi wydarzeniami
- **Widok miesięczny kalendarza** - pelny przeglad wydarzen

## Algorytm automatycznego planowania

Scheduler uwzglednia:
1. **Priorytety** - zadania o wysokim priorytecie sa planowane najpierw
2. **Terminy** - zadania z blizszym terminem sa planowane wczesniej
3. **Godziny pracy** - domyslnie 9:00–18:00 (konfigurowalne)
4. **Bufor** - 15 minut przerwy miedzy zadaniami
5. **Konflikty** - sprawdza istniejace wydarzenia w kalendarzu
6. **Horyzont** - planuje na 7 dni do przodu

## Konfiguracja Google Cloud Console (wymagane przed uruchomieniem)

1. Wejdz na [console.cloud.google.com](https://console.cloud.google.com)
2. Stworz nowy projekt lub wybierz istniejacy
3. Wlacz **Google Calendar API** (APIs & Services > Library)
4. Stworz **OAuth 2.0 Client ID** dla aplikacji Android:
   - Application type: Android
   - Package name: `com.motion.planner`
   - SHA-1: wynik `./gradlew signingReport`
5. Pobierz `google-services.json` i umies w katalogu `app/`

## Stack technologiczny

| Warstwa | Technologia |
|---------|-------------|
| UI | Jetpack Compose + Material 3 |
| Architektura | MVVM + Clean Architecture |
| DI | Hilt |
| Baza danych | Room |
| Async | Coroutines + Flow |
| Auth | Google Sign-In |
| Kalendarz | Google Calendar API v3 |
| Build | Gradle KTS |

## Struktura projektu

```
app/src/main/java/com/motion/planner/
├── data/
│   ├── local/          # Room database, DAOs, entities
│   ├── remote/         # Google Calendar API service
│   └── repository/     # Implementacje repozytoriow
├── domain/
│   ├── model/          # Modele domenowe (Task, CalendarEvent, ...)
│   ├── repository/     # Interfejsy repozytoriow
│   ├── scheduler/      # AutoScheduler - algorytm planowania
│   └── usecase/        # Use cases
├── presentation/
│   ├── auth/           # Ekran logowania
│   ├── dashboard/      # Ekran glowny (dzis)
│   ├── tasks/          # Lista zadan + dodawanie
│   ├── calendar/       # Widok kalendarza
│   ├── navigation/     # Nawigacja
│   └── theme/          # Kolory, typografia, motyw
└── di/                 # Moduly Hilt
```

## Uruchomienie

```bash
# Sklonuj repozytorium
git clone ...

# Dodaj google-services.json do app/
cp ~/Downloads/google-services.json app/

# Zbuduj i uruchom
./gradlew installDebug
```
