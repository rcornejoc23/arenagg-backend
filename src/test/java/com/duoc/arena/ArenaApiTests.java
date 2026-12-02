package com.duoc.arena;

import com.duoc.arena.repository.UsuarioRepository;
import com.duoc.arena.security.JwtService;
import com.jayway.jsonpath.JsonPath;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Pruebas de integracion: Controller + Seguridad + Service + base H2 en memoria
@SpringBootTest
@AutoConfigureMockMvc
class ArenaApiTests {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private JwtService jwtService;
    @Autowired
    private UsuarioRepository usuarioRepository;

    private static int n = 0;

    private String token(String correo) {
        return "Bearer " + jwtService.crearAccess(usuarioRepository.findByCorreo(correo).orElseThrow());
    }

    private String admin() {
        return token("admin@arena.cl");
    }

    private String organizador() {
        return token("organizador@arena.cl");
    }

    private MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder r, String token, String body) {
        if (token != null) {
            r.header("Authorization", token);
        }
        return r.contentType(MediaType.APPLICATION_JSON).content(body);
    }

    private long crear(String ruta, String body) throws Exception {
        MvcResult r = mvc.perform(json(post(ruta), organizador(), body)).andExpect(status().isCreated()).andReturn();
        return ((Number) JsonPath.read(r.getResponse().getContentAsString(), "$.id")).longValue();
    }

    private long juego() throws Exception {
        return crear("/api/juegos", "{\"nombre\":\"Juego" + ++n + "\",\"genero\":\"MOBA\",\"plataforma\":\"PC\"}");
    }

    private long sede() throws Exception {
        return crear("/api/sedes", "{\"nombre\":\"Sede" + ++n + "\",\"ciudad\":\"Santiago\",\"capacidad\":100}");
    }

    private String torneoJson(long juego, long sede, int cupos, String estado) {
        return """
                {"nombre":"Torneo %d","fechaInicio":"2027-01-10","fechaFin":"2027-01-12","cupos":%d,"premio":100000,
                 "estado":"%s","juego":{"id":%d},"sede":{"id":%d}}""".formatted(++n, cupos, estado, juego, sede);
    }

    private long torneo(int cupos) throws Exception {
        return crear("/api/torneos", torneoJson(juego(), sede(), cupos, "PROXIMO"));
    }

    private long equipo() throws Exception {
        n++;
        return crear("/api/equipos", "{\"nombre\":\"Equipo" + n + "\",\"tag\":\"E" + n + "\",\"pais\":\"Chile\"}");
    }

    private String inscripcionJson(long torneo, long equipo, String estado) {
        return "{\"torneo\":{\"id\":" + torneo + "},\"equipo\":{\"id\":" + equipo + "},\"estado\":\"" + estado + "\"}";
    }

    private String partidaJson(long torneo, long a, long b, Integer pa, Integer pb) {
        return """
                {"torneo":{"id":%d},"equipoA":{"id":%d},"equipoB":{"id":%d},"ronda":"Final",
                 "fecha":"2027-01-12T18:00:00","puntajeA":%s,"puntajeB":%s}""".formatted(torneo, a, b, pa, pb);
    }

    private void borrar(String ruta, int estado) throws Exception {
        mvc.perform(delete(ruta).header("Authorization", admin())).andExpect(status().is(estado));
    }

    @Test
    void crudCompletoDeLasOchoEntidades() throws Exception {
        long juego = juego();
        long sede = sede();
        long torneo = crear("/api/torneos", torneoJson(juego, sede, 8, "PROXIMO"));
        long a = equipo();
        long b = equipo();
        long jugador = crear("/api/jugadores", "{\"nickname\":\"Nick" + ++n + "\",\"nombre\":\"Ana\",\"rol\":\"Capitan\",\"edad\":20,\"equipo\":{\"id\":" + a + "}}");
        long insA = crear("/api/inscripciones", inscripcionJson(torneo, a, "PENDIENTE"));
        long insB = crear("/api/inscripciones", inscripcionJson(torneo, b, "CONFIRMADA"));
        long partida = crear("/api/partidas", partidaJson(torneo, a, b, null, null));
        long patrocinador = crear("/api/patrocinadores", "{\"nombre\":\"Marca\",\"aporte\":5000,\"torneo\":{\"id\":" + torneo + "}}");

        for (String ruta : List.of("juegos/" + juego, "sedes/" + sede, "torneos/" + torneo, "equipos/" + a, "jugadores/" + jugador,
                "inscripciones/" + insA, "partidas/" + partida, "patrocinadores/" + patrocinador)) {
            mvc.perform(get("/api/" + ruta)).andExpect(status().isOk()).andExpect(jsonPath("$.id").exists());
        }
        mvc.perform(json(put("/api/juegos/" + juego), organizador(), "{\"nombre\":\"Editado" + ++n + "\",\"genero\":\"Shooter\",\"plataforma\":\"PC\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.genero").value("Shooter"));
        mvc.perform(json(put("/api/sedes/" + sede), organizador(), "{\"nombre\":\"SedeEd" + ++n + "\",\"ciudad\":\"Valparaiso\",\"capacidad\":50}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.ciudad").value("Valparaiso"));
        mvc.perform(json(put("/api/torneos/" + torneo), organizador(), torneoJson(juego, sede, 10, "EN_CURSO")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("EN_CURSO"));
        mvc.perform(json(put("/api/equipos/" + a), organizador(), "{\"nombre\":\"Renombrado" + ++n + "\",\"tag\":\"rn" + n + "\",\"pais\":\"Peru\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.tag").value("RN" + n));
        mvc.perform(json(put("/api/jugadores/" + jugador), organizador(), "{\"nickname\":\"Libre" + ++n + "\",\"nombre\":\"Ana\",\"rol\":\"Suplente\",\"edad\":21}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.equipo").isEmpty());
        mvc.perform(json(put("/api/inscripciones/" + insA), organizador(), inscripcionJson(torneo, a, "CONFIRMADA")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("CONFIRMADA"));
        mvc.perform(json(put("/api/partidas/" + partida), organizador(), partidaJson(torneo, a, b, 1, 3)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.ganador").value(org.hamcrest.Matchers.startsWith("Equipo")));
        mvc.perform(json(put("/api/patrocinadores/" + patrocinador), organizador(), "{\"nombre\":\"Marca 2\",\"aporte\":9000,\"torneo\":{\"id\":" + torneo + "}}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.aporte").value(9000));

        // En orden inverso, para no chocar con las reglas de eliminacion
        for (String ruta : List.of("partidas/" + partida, "patrocinadores/" + patrocinador, "inscripciones/" + insA, "inscripciones/" + insB,
                "jugadores/" + jugador, "equipos/" + a, "equipos/" + b, "torneos/" + torneo, "sedes/" + sede, "juegos/" + juego)) {
            borrar("/api/" + ruta, 204);
            mvc.perform(get("/api/" + ruta)).andExpect(status().isNotFound());
        }
    }

    @Test
    void crudUsuarioSoloAdmin() throws Exception {
        String body = "{\"nombre\":\"Eva\",\"correo\":\"eva@arena.cl\",\"password\":\"Clave123\",\"rol\":\"ORGANIZADOR\"}";
        mvc.perform(json(post("/api/usuarios"), organizador(), body)).andExpect(status().isForbidden());
        MvcResult r = mvc.perform(json(post("/api/usuarios"), admin(), body)).andExpect(status().isCreated())
                .andExpect(jsonPath("$.password").doesNotExist()).andReturn();
        long id = ((Number) JsonPath.read(r.getResponse().getContentAsString(), "$.id")).longValue();
        mvc.perform(get("/api/usuarios/" + id).header("Authorization", admin())).andExpect(status().isOk());
        mvc.perform(json(put("/api/usuarios/" + id), admin(), "{\"nombre\":\"Eva Paz\",\"correo\":\"eva@arena.cl\",\"password\":\"\",\"rol\":\"ADMIN\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.rol").value("ADMIN"));
        mvc.perform(json(post("/api/usuarios"), admin(), body)).andExpect(status().isConflict());
        borrar("/api/usuarios/" + id, 204);
        long propio = usuarioRepository.findByCorreo("admin@arena.cl").orElseThrow().getId();
        borrar("/api/usuarios/" + propio, 409);
    }

    @Test
    void permisos() throws Exception {
        mvc.perform(get("/api/torneos")).andExpect(status().isOk());
        mvc.perform(json(post("/api/juegos"), null, "{}")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/usuarios")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/usuarios").header("Authorization", organizador())).andExpect(status().isForbidden());
        mvc.perform(get("/api/usuarios").header("Authorization", admin())).andExpect(status().isOk());
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk()).andExpect(jsonPath("$.paths['/api/partidas/{id}'].delete").exists());
    }

    @Test
    void reglasDeTorneoYEliminacion() throws Exception {
        long juego = juego();
        long sede = sede();
        String malo = torneoJson(juego, sede, 8, "PROXIMO").replace("2027-01-12", "2027-01-01");
        mvc.perform(json(post("/api/torneos"), organizador(), malo)).andExpect(status().isBadRequest());
        crear("/api/torneos", torneoJson(juego, sede, 8, "PROXIMO"));
        borrar("/api/juegos/" + juego, 409);
        borrar("/api/sedes/" + sede, 409);
        mvc.perform(json(post("/api/juegos"), organizador(), "{\"nombre\":\"\"}")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nombre").exists());
        mvc.perform(json(post("/api/equipos"), organizador(), "{\"nombre\":\"Otro\",\"tag\":\"and\",\"pais\":\"Chile\"}"))
                .andExpect(status().isConflict());
        borrar("/api/equipos/1", 409);
    }

    @Test
    void reglasDeInscripcion() throws Exception {
        long juego = juego();
        long sede = sede();
        long torneo = crear("/api/torneos", torneoJson(juego, sede, 3, "PROXIMO"));
        long a = equipo();
        crear("/api/inscripciones", inscripcionJson(torneo, a, "CONFIRMADA"));
        mvc.perform(json(post("/api/inscripciones"), organizador(), inscripcionJson(torneo, a, "PENDIENTE"))).andExpect(status().isConflict());
        crear("/api/inscripciones", inscripcionJson(torneo, equipo(), "PENDIENTE"));
        crear("/api/inscripciones", inscripcionJson(torneo, equipo(), "PENDIENTE"));
        long d = equipo();
        mvc.perform(json(post("/api/inscripciones"), organizador(), inscripcionJson(torneo, d, "PENDIENTE")))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.error").value("El torneo no tiene cupos disponibles"));
        // Una rechazada no ocupa cupo
        crear("/api/inscripciones", inscripcionJson(torneo, d, "RECHAZADA"));
        mvc.perform(json(put("/api/torneos/" + torneo), organizador(), torneoJson(juego, sede, 2, "PROXIMO")))
                .andExpect(status().isConflict());
        mvc.perform(json(post("/api/inscripciones"), organizador(), inscripcionJson(1, equipo(), "PENDIENTE")))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.error").value("El torneo ya finalizo"));
    }

    @Test
    void reglasDePartida() throws Exception {
        long torneo = torneo(8);
        long a = equipo();
        long b = equipo();
        long ins = crear("/api/inscripciones", inscripcionJson(torneo, a, "CONFIRMADA"));
        mvc.perform(json(post("/api/partidas"), organizador(), partidaJson(torneo, a, a, null, null))).andExpect(status().isBadRequest());
        mvc.perform(json(post("/api/partidas"), organizador(), partidaJson(torneo, a, b, null, null))).andExpect(status().isConflict());
        crear("/api/inscripciones", inscripcionJson(torneo, b, "PENDIENTE"));
        crear("/api/partidas", partidaJson(torneo, a, b, 2, 0));
        borrar("/api/inscripciones/" + ins, 409);
        borrar("/api/torneos/" + torneo, 409);
    }

    @Test
    void sesionLoginRefreshYLogout() throws Exception {
        MvcResult r = mvc.perform(json(post("/api/auth/login"), null, "{\"correo\":\"organizador@arena.cl\",\"password\":\"Orga123\"}"))
                .andExpect(status().isOk()).andReturn();
        Cookie cookie = r.getResponse().getCookie("refreshToken");
        assertTrue(r.getResponse().getHeader("Set-Cookie").contains("HttpOnly"));
        mvc.perform(post("/api/auth/refresh").cookie(cookie)).andExpect(status().isOk()).andExpect(jsonPath("$.usuario.rol").value("ORGANIZADOR"));
        mvc.perform(post("/api/auth/logout").cookie(cookie)).andExpect(status().isNoContent());
        mvc.perform(post("/api/auth/refresh").cookie(cookie)).andExpect(status().isUnauthorized());
        mvc.perform(json(post("/api/auth/login"), null, "{\"correo\":\"admin@arena.cl\",\"password\":\"mala\"}")).andExpect(status().isUnauthorized());
    }
}
