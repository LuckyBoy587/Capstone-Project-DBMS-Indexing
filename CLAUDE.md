# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

### Quick Start (Windows)
```bash
./start-all.bat   # Kills ports 5173/8080, then starts both services
./db-reset.bat    # Resets the database to seed state
```

### Backend (Spring Boot, port 8080)
```bash
cd InternshipTrainingPlacement
./mvnw spring-boot:run   # Run
mvn test                 # Test
mvn clean install        # Build JAR
```

### Frontend (React/Vite, port 5173)
```bash
cd frontend
npm install   # First time
npm run dev   # Dev server (proxies API to :8080)
npm run build
```

### Database
- Default credentials: `root` / `root`, database: `itp_db`
- Schema: `DB Setup/base_schema.sql` → `DB Setup/seed.sql`
- Or run `DB Setup/complete-setup.sql` for a single-shot setup

---

## Architecture

### Backend (Layered)
```
Controller → Service → Repository → Entity (JPA/Hibernate) → MySQL
```

**Auth flow**: `POST /api/auth/login` returns a JWT. The `JwtAuthenticationFilter` validates it on every request. Roles (`ROLE_STUDENT`, `ROLE_RECRUITER`, `ROLE_FACULTY_MENTOR`, `ROLE_PLACEMENT_CELL`) are embedded in the token and enforced via `@PreAuthorize` on controller methods. OAuth2 (GitHub/Google) is handled in `AuthController` with a callback flow.

**Application workflow** (multi-role):
1. Student applies to an `Opportunity` → creates `Application`
2. Faculty Mentor approves → status advances
3. Recruiter shortlists → `DriveRound` + `ApplicationRoundProgress` records created
4. Rounds progress (aptitude → technical → HR) tracked per round

**PRI v1.3 (Placement Readiness Index)**: Computed in `ReadinessService`. Formula weights are externalized in `application.properties` under `readiness.weight.*` (PSS=40, DBS=15, CSS=25, SES=10, VS=10). LeetCode data is synced nightly at 2AM via `SyncSchedulerService`.

### Frontend (React SPA)
- `AuthContext.jsx` — holds JWT + decoded user (role, studentId). All protected routes check this.
- `api/axios.js` — single Axios instance; attaches `Authorization: Bearer <token>` to every request automatically.
- Pages map 1-to-1 with user roles; role-based routing lives in `App.jsx`.

### Key Backend Patterns
- **All API I/O uses DTOs** — never expose entities directly. DTOs live in `dto/` subdirectories.
- **Error handling**: Throw an `ApiException` subclass anywhere; `GlobalExceptionHandler` converts it to a structured JSON error response.
- **Caching**: Caffeine cache configured in `config/CacheConfig.java` — used for readiness scores and LeetCode data.
- **Lombok** is used throughout — expect `@Data`, `@Builder`, `@NoArgsConstructor` instead of explicit getters/setters.

---

## Reference Docs

| Doc | Purpose |
|-----|---------|
| `AGENTS.md` | Detailed project context and conventions |
| `docs/BACKEND_API_DOCUMENTATION.md` | Full REST API reference with request/response schemas |
| `docs/placement-cell-integration.md` | Role definitions and application workflow |
| `DB Setup/base_schema.sql` | Authoritative database schema |
