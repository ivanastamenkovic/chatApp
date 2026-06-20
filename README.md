# Projektni zadatak: SVT i KVT

# SitApp - Projektni zadatak

**Student:** SR 24/2024 - Ivana Stamenković

**Univerzitet u Novom Sadu - Fakultet tehničkih nauka**  
Katedra za Informatiku | Softverske i informacione tehnologije  
Školska godina: 2025/2026

---

## O projektu

SitApp je aplikacija za razmenu poruka po uzoru na WhatsApp.  
Aplikacija je implementirana kao full-stack projekat u okviru predmeta Serverske veb tehnologije (SVT) i Klijentske veb tehnologije (KVT).

### Tehnologije

| Sloj | Tehnologija |
|------|-------------|
| Frontend | Angular 17+, TypeScript |
| Backend | Spring Boot, Spring Security, PostgreSQL |
| Mikroservis | Node.js (glasovne poruke) |
| Real-time | WebSocket / STOMP |

---

## Arhitektura

Aplikacija prati troSlojnu arhitekturu raspoređenu na tri uređaja: veb pretraživač, Spring Boot kontejner i PostgreSQL bazu podataka.

![Arhitektura](https://i.imgur.com/NHSxwgG.png)

> 📐 [Otvori dijagram na draw.io](https://drive.google.com/file/d/11fKi8_KsOiWPvx6JI8a_UJjNmLjgFvas/view?usp=sharing) 

Komunikacija između slojeva:

- **Frontend ↔ Backend** - REST (JSON) preko HTTP, JWT token u `Authorization` zaglavlju
- **Backend ↔ Baza** - JDBC (SQL) preko HikariCP konekcijskog pula
- **Real-time** - WebSocket / STOMP za isporuku poruka bez osvežavanja stranice

### Slojevi backend aplikacije

```
REST kontroleri       →  ConversationController, MessageController, UserController
Spring servisi        →  ConversationService, MessageService, UserService, AuthService
JPA entiteti          →  User, Conversation, Message
Spring repozitorijumi →  UserRepository, ConversationRepository, MessageRepository
```

---

## Kontrolne tačke

### KT1 - u toku
- [x] UML dijagram arhitekture
- [x] ERD dijagram baze podataka
- [x] [K1] Registracija korisnika
- [x] [K2] Prijava i odjava
- [x] [K3] Pretraga korisnika
- [x] [K4] Slanje i prijem poruka
- [x] [K6] Pregled razgovora
