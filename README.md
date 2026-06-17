# TaskHub

TaskHub to aplikacja WWW w Javie/Spring Boot do zarządzania projektami studenckimi, zadaniami, notatkami i współpracą zespołową.

## Uruchomienie w Dockerze

```bash
docker compose up --build
```

Aplikacja: `http://localhost:8080`

Baza PostgreSQL działa w kontenerze i jest podłączona automatycznie.

## Konta testowe

- admin / admin123
- user / user123
- ania / ania123
- viewer / viewer123

## Najważniejsze funkcjonalności

- Logowanie i rejestracja użytkowników.
- Role: administrator, użytkownik, viewer.
- Panel administratora z listą użytkowników i zmianą ról.
- CRUD projektów w MVC.
- CRUD zadań w MVC.
- CRUD notatek do zadań w MVC.
- CRUD notatek do kolokwiów w MVC.
- REST API dla projektów, zadań i notatek.
- Klient REST pobierający projekty z endpointu `/api/projects`.
- Współdzielenie projektu z konkretnym użytkownikiem.
- Publiczny link do projektu dostępny bez logowania.
- Sortowanie projektów po deadline, nazwie, priorytecie i statusie w dwóch kierunkach.
- Zapamiętywanie sortowania i filtra daty w ciasteczkach.
- Filtrowanie projektów po dacie oraz statusie.
- Projekty robocze przechowywane w sesji i zapisywane do bazy przy wylogowaniu albo ręcznym zapisie.
- Widok przypomnień po zalogowaniu, gdy notatka ma datę bieżącą.
- Formularze Thymeleaf z walidacją i komunikatami błędów.
- Styl dostosowany pod czytelność i podstawowe zasady WCAG 2.1.

## Spełnione wymagania techniczne

- Co najmniej 3 klasy domeny: `Project`, `TaskItem`, `TaskNote`, `ColloquiumNote`, `AppUser`.
- Relacja kompozycji: `Project` zawiera `TaskItem`, a `TaskItem` zawiera `TaskNote`.
- Zróżnicowane typy pól: `String`, `Integer`, `Double`, `LocalDate`, `LocalDateTime`, `Enum`, `boolean`.
- Ograniczenia walidacyjne: `@NotBlank`, `@Size`, `@Pattern`, `@Email`, `@FutureOrPresent`, `@PastOrPresent`, `@Min`, `@Max`, `@DecimalMin`, `@DecimalMax`, walidator dat projektu.
- Baza danych PostgreSQL z relacjami JPA.
- Spring Security z bazą danych.
- Sesja i ciasteczka.
- MVC, REST i klient REST.
