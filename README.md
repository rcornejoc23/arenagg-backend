# ArenaGG - Backend

API REST para gestionar torneos de eSports. Examen de Desarrollo Fullstack II.
Integrantes: Renato Cornejo y Boris Ortega.

Spring Boot 4.1.2 · Java 21 · H2 · JWT · Swagger. Arquitectura **Entity → Repository → Service → Controller**.

## Ejecutar
```bash
./mvnw spring-boot:run
```
- API: `http://localhost:8080`
- Swagger: `http://localhost:8080/swagger-ui.html`
- Consola H2: `http://localhost:8080/h2-console` (URL `jdbc:h2:file:./data/arena`, usuario `sa`, sin contraseña)

## Usuarios de demostración
| Rol | Correo | Contraseña | Puede |
|---|---|---|---|
| ADMIN | `admin@arena.cl` | `Admin123` | Todo, incluidos los usuarios |
| ORGANIZADOR | `organizador@arena.cl` | `Orga123` | CRUD de las 8 entidades del torneo |

Ver torneos, equipos y resultados (GET) es público.

## Entidades y CRUD
Cada una tiene `GET /api/<recurso>`, `GET /{id}`, `POST`, `PUT /{id}` y `DELETE /{id}`.

| Entidad | Recurso | Reglas principales |
|---|---|---|
| Juego | `/api/juegos` | Nombre único; no se elimina con torneos |
| Sede | `/api/sedes` | Nombre único; no se elimina con torneos |
| Torneo | `/api/torneos` | Fecha de término no anterior al inicio; no bajar cupos bajo los ocupados |
| Equipo | `/api/equipos` | Nombre y tag únicos; no se elimina con jugadores, inscripciones o partidas |
| Jugador | `/api/jugadores` | Nickname único; sin equipo queda como agente libre |
| Inscripción | `/api/inscripciones` | Una por equipo y torneo; respeta los cupos; no en torneos finalizados |
| Partida | `/api/partidas` | Equipos distintos e inscritos en el torneo; el ganador se calcula |
| Patrocinador | `/api/patrocinadores` | Aporte no negativo |
| Usuario | `/api/usuarios` | Solo ADMIN; correo único; no puede eliminarse a sí mismo |

## Variables de entorno (opcionales)
| Variable | Uso |
|---|---|
| `JWT_SECRET` | Clave de firma, mínimo 32 caracteres. Sin ella se genera una al iniciar |
| `COOKIE_SECURE` | `true` en HTTPS |
| `CORS_ORIGEN` | Origen del frontend, por defecto `http://localhost:5173` |

## Pruebas
```bash
./mvnw test
```
