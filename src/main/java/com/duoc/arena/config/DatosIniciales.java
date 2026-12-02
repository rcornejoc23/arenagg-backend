package com.duoc.arena.config;

import com.duoc.arena.entity.*;
import com.duoc.arena.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

// Carga datos de demostracion solo si la base esta vacia
@Component
public class DatosIniciales implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final JuegoRepository juegoRepository;
    private final SedeRepository sedeRepository;
    private final TorneoRepository torneoRepository;
    private final EquipoRepository equipoRepository;
    private final JugadorRepository jugadorRepository;
    private final InscripcionRepository inscripcionRepository;
    private final PartidaRepository partidaRepository;
    private final PatrocinadorRepository patrocinadorRepository;
    private final PasswordEncoder passwordEncoder;

    public DatosIniciales(UsuarioRepository usuarioRepository,
                          JuegoRepository juegoRepository,
                          SedeRepository sedeRepository,
                          TorneoRepository torneoRepository,
                          EquipoRepository equipoRepository,
                          JugadorRepository jugadorRepository,
                          InscripcionRepository inscripcionRepository,
                          PartidaRepository partidaRepository,
                          PatrocinadorRepository patrocinadorRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.juegoRepository = juegoRepository;
        this.sedeRepository = sedeRepository;
        this.torneoRepository = torneoRepository;
        this.equipoRepository = equipoRepository;
        this.jugadorRepository = jugadorRepository;
        this.inscripcionRepository = inscripcionRepository;
        this.partidaRepository = partidaRepository;
        this.patrocinadorRepository = patrocinadorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (usuarioRepository.count() > 0) {
            return;
        }
        usuario("Administrador", "admin@arena.cl", "Admin123", Rol.ADMIN);
        usuario("Organizador", "organizador@arena.cl", "Orga123", Rol.ORGANIZADOR);

        Juego lol = juego("League of Legends", "MOBA", "PC");
        Juego valorant = juego("Valorant", "Shooter tactico", "PC");
        Juego rocket = juego("Rocket League", "Deportes", "Multiplataforma");

        Sede arena = sede("Movistar Arena", "Santiago", 12000);
        Sede duoc = sede("Auditorio Duoc UC", "Santiago", 400);

        Torneo copa = torneo("Copa Invierno LoL", LocalDate.of(2026, 7, 10), LocalDate.of(2026, 7, 12), 8, 1500000L,
                EstadoTorneo.FINALIZADO, lol, arena);
        Torneo liga = torneo("Liga Universitaria Valorant", LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 20), 16, 800000L,
                EstadoTorneo.PROXIMO, valorant, duoc);
        torneo("Rocket Cup Verano", LocalDate.of(2027, 1, 18), LocalDate.of(2027, 1, 19), 8, 300000L,
                EstadoTorneo.PROXIMO, rocket, duoc);

        Equipo andes = equipo("Andes Esports", "AND", "Chile");
        Equipo condor = equipo("Condor Gaming", "CDR", "Chile");
        Equipo pampa = equipo("Pampa Five", "PMP", "Argentina");
        Equipo inti = equipo("Inti Squad", "INT", "Peru");

        jugador("Kraken", "Matias Rojas", "Capitan", 21, andes);
        jugador("Nube", "Camila Soto", "Soporte", 19, andes);
        jugador("Rayo", "Diego Fuentes", "Capitan", 23, condor);
        jugador("Mate", "Lucia Gomez", "Tirador", 20, pampa);
        jugador("Sol", "Andres Quispe", "Capitan", 22, inti);
        jugador("Libre", "Tomas Vera", "Suplente", 18, null);

        inscripcion(copa, andes, EstadoInscripcion.CONFIRMADA);
        inscripcion(copa, condor, EstadoInscripcion.CONFIRMADA);
        inscripcion(liga, andes, EstadoInscripcion.CONFIRMADA);
        inscripcion(liga, pampa, EstadoInscripcion.PENDIENTE);
        inscripcion(liga, inti, EstadoInscripcion.CONFIRMADA);

        partida(copa, andes, condor, "Final", LocalDateTime.of(2026, 7, 12, 18, 0), 3, 1);
        partida(liga, andes, inti, "Cuartos", LocalDateTime.of(2026, 12, 15, 16, 0), null, null);

        patrocinador("TecnoGamer", 500000L, copa);
        patrocinador("Energia Max", 250000L, liga);
    }

    private Juego juego(String nombre, String genero, String plataforma) {
        Juego J = new Juego();
        J.setNombre(nombre);
        J.setGenero(genero);
        J.setPlataforma(plataforma);
        return juegoRepository.save(J);
    }

    private Sede sede(String nombre, String ciudad, Integer capacidad) {
        Sede S = new Sede();
        S.setNombre(nombre);
        S.setCiudad(ciudad);
        S.setCapacidad(capacidad);
        return sedeRepository.save(S);
    }

    private Torneo torneo(String nombre, LocalDate fechaInicio, LocalDate fechaFin, Integer cupos, Long premio,
                          EstadoTorneo estado, Juego juego, Sede sede) {
        Torneo T = new Torneo();
        T.setNombre(nombre);
        T.setFechaInicio(fechaInicio);
        T.setFechaFin(fechaFin);
        T.setCupos(cupos);
        T.setPremio(premio);
        T.setEstado(estado);
        T.setJuego(juego);
        T.setSede(sede);
        return torneoRepository.save(T);
    }

    private Equipo equipo(String nombre, String tag, String pais) {
        Equipo E = new Equipo();
        E.setNombre(nombre);
        E.setTag(tag);
        E.setPais(pais);
        return equipoRepository.save(E);
    }

    private void jugador(String nickname, String nombre, String rol, Integer edad, Equipo equipo) {
        Jugador J = new Jugador();
        J.setNickname(nickname);
        J.setNombre(nombre);
        J.setRol(rol);
        J.setEdad(edad);
        J.setEquipo(equipo);
        jugadorRepository.save(J);
    }

    private void partida(Torneo torneo, Equipo equipoA, Equipo equipoB, String ronda, LocalDateTime fecha,
                         Integer puntajeA, Integer puntajeB) {
        Partida P = new Partida();
        P.setTorneo(torneo);
        P.setEquipoA(equipoA);
        P.setEquipoB(equipoB);
        P.setRonda(ronda);
        P.setFecha(fecha);
        P.setPuntajeA(puntajeA);
        P.setPuntajeB(puntajeB);
        partidaRepository.save(P);
    }

    private void patrocinador(String nombre, Long aporte, Torneo torneo) {
        Patrocinador P = new Patrocinador();
        P.setNombre(nombre);
        P.setAporte(aporte);
        P.setTorneo(torneo);
        patrocinadorRepository.save(P);
    }

    private void usuario(String nombre, String correo, String password, Rol rol) {
        Usuario u = new Usuario();
        u.setNombre(nombre);
        u.setCorreo(correo);
        u.setPassword(passwordEncoder.encode(password));
        u.setRol(rol);
        usuarioRepository.save(u);
    }

    private void inscripcion(Torneo torneo, Equipo equipo, EstadoInscripcion estado) {
        Inscripcion i = new Inscripcion();
        i.setTorneo(torneo);
        i.setEquipo(equipo);
        i.setEstado(estado);
        i.setFecha(LocalDate.now());
        inscripcionRepository.save(i);
    }
}
