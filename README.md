# BBW Upload Storage PaaS

Ein modulares Datei-Upload-PaaS und Speichersystem mit Spring Boot Backend und React Frontend.

## Projektübersicht

Dieses Projekt besteht aus drei Komponenten:

- **bbw-upload-storage-paas**: Spring Boot Backend mit REST API
- **bbw-upload-storage-client**: React + Vite Frontend
- **storage**: Verzeichnis für hochgeladene Dateien

## Quick Start

### Voraussetzungen

- **Java 21** (für Backend)
- **Node.js 18+** (für Frontend)
- **Maven 3.8+** (für Backend)

### Backend starten

```bash
cd bbw-upload-storage-paas

# Abhängigkeiten installieren und Projekt bauen
./mvnw clean install

# Entwicklungsserver starten
./mvnw spring-boot:run
```

Der Backend läuft dann auf: **http://localhost:8080**

**API Dokumentation**: http://localhost:8080/swagger-ui.html

### Frontend starten

```bash
cd bbw-upload-storage-client

# Abhängigkeiten installieren
npm install

# Entwicklungsserver starten
npm run dev
```

Der Frontend läuft dann auf: **http://localhost:5173**

## Projektstruktur

```
bbw-upload-storage/
├── bbw-upload-storage-paas/     # Spring Boot Backend
│   ├── src/
│   ├── pom.xml                  # Maven Konfiguration
│   ├── .env.local.example       # Umgebungsvariablen Template
│   └── mvnw                     # Maven Wrapper
├── bbw-upload-storage-client/   # React + Vite Frontend
│   ├── src/                     # React Source Code
│   ├── package.json             # NPM Abhängigkeiten
│   ├── vite.config.js           # Vite Konfiguration
│   └── index.html               # HTML Einstiegspunkt
├── storage/                      # Speicherverzeichnis für Dateien
└── README.md                     # Diese Datei
```

## Konfiguration

### Backend Umgebungsvariablen

```bash
cd bbw-upload-storage-paas
cp .env.local.example .env.local
```

Bearbeite `.env.local` mit deinen lokalen Einstellungen.

## Testen

### Frontend Tests

```bash
cd bbw-upload-storage-client

# Im Entwicklungsmodus testen
npm run dev

# Produktions-Build testen
npm run build
npm run preview
```

**Manuelle Tests im Browser**:

1. Frontend unter http://localhost:5173 öffnen
2. Dateien hochladen und Funktionalität überprüfen
3. Browser DevTools nutzen (F12) für Debugging
4. Netzwerk-Tab überprüfen, um API-Aufrufe zu sehen

### Backend Tests

```bash
cd bbw-upload-storage-paas

# Unit Tests ausführen
./mvnw test

# Projekt bauen
./mvnw clean build

# SpringBoot Anwendung im Debug-Modus starten
./mvnw spring-boot:run -Dspring-boot.run.arguments="--debug"
```

## API Endpoints

Die API ist unter http://localhost:8080/swagger-ui.html dokumentiert.

Wichtige Endpoints:
- `GET /api/...` - Datenabruf
- `POST /api/...` - Datei hochladen
- `DELETE /api/...` - Dateien löschen

Vollständige OpenAPI/Swagger Dokumentation verfügbar.

## Technologie Stack

### Backend
- **Spring Boot 4.1.0**
- **Java 21**
- **Spring Web MVC**
- **SpringDoc OpenAPI** (Swagger UI)
- **Lombok** (Code Generation)
- **Spring Boot DevTools** (Hot Reload)

### Frontend
- **React 18.3.1**
- **Vite 4.5.0** (Build Tool)
- **JavaScript ES Modules**

## Ressourcen für Lernende

### Dokumentation
- [Spring Boot Dokumentation](https://spring.io/projects/spring-boot)
- [React Dokumentation](https://react.dev)
- [Vite Dokumentation](https://vitejs.dev)
- [OpenAPI/Swagger](https://swagger.io)

### Häufige Aufgaben

**Neue API Endpoint erstellen**:
1. Controller Klasse in `src/main/java/ch/bbw` erstellen
2. Mit `@RestController` und Route-Mapping annotieren
3. Tests in `src/test/java` hinzufügen
4. Backend neu starten, Swagger UI zeigt neue Endpoints

**Neue React Komponente erstellen**:
1. Neue `.jsx` Datei in `src/components/` erstellen
2. In entsprechende Parent-Komponente importieren
3. Browser Auto-Refresh zeigt Änderungen sofort

## Troubleshooting

### Backend startet nicht
```bash
# Port 8080 bereits in Nutzung?
lsof -i :8080

# Java Version prüfen
java -version  # sollte 21.x sein

# Clean Build versuchen
./mvnw clean install
```

### Frontend zeigt nichts
```bash
# Node Abhängigkeiten neu installieren
rm -rf node_modules package-lock.json
npm install

# Vite Server neu starten
npm run dev
```

### Datei-Upload funktioniert nicht
- Überprüfen ob Backend auf Port 8080 läuft
- Browser Console (F12) auf Fehler prüfen
- Network Tab prüfen: wird POST Request gesendet?
- `storage/` Verzeichnis existiert und beschreibbar ist

## Entwicklungsworkflow

1. **Branching**: Für Features: `feature/feature-name`, für Bugfixes: `fix/bug-name`
2. **Commits**: Aussagekräftige Commit Messages schreiben
3. **Testing**: Vor Push testen (Frontend im Browser, Backend Unit Tests)
4. **Pull Requests**: Änderungen via PR vor dem Merge reviewen

## Build & Deployment

### Frontend bauen
```bash
cd bbw-upload-storage-client
npm run build
# Output in `dist/` Verzeichnis
```

### Backend bauen
```bash
cd bbw-upload-storage-paas
./mvnw clean package
# JAR File in `target/bbw-upload-storage-0.0.1-SNAPSHOT.jar`
```

## Lizenz

Projekt der BBW (Berufsbildungsschule Winterthur)

## Fragen?

Bei Fragen oder Problemen:
1. Diese README durchlesen
2. GitHub Issues nutzen
3. Team ansprechen
