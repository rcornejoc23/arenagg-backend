package com.duoc.arena.security;

import com.duoc.arena.entity.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.security.Keys;
import com.duoc.arena.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;
import java.util.Optional;

// Genera y verifica los tokens JWT
@Service
public class JwtService {

    public static final String ACCESS = "access";
    public static final String REFRESH = "refresh";

    private final SecretKey clave;
    private final Duration duracionAccess;
    private final Duration duracionRefresh;
    private final UsuarioRepository usuarioRepository;

    public JwtService(@Value("${jwt.secret}") String secreto,
                      @Value("${jwt.access-minutos}") long minutos,
                      @Value("${jwt.refresh-dias}") long dias,
                      UsuarioRepository usuarioRepository) {
        // La clave debe tener al menos 32 caracteres (HS256)
        this.clave = secreto.isBlank() ? Jwts.SIG.HS256.key().build()
                : Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
        this.duracionAccess = Duration.ofMinutes(minutos);
        this.duracionRefresh = Duration.ofDays(dias);
        this.usuarioRepository = usuarioRepository;
    }

    public String crearAccess(Usuario usuario) {
        return crear(usuario, ACCESS, duracionAccess);
    }

    public String crearRefresh(Usuario usuario) {
        return crear(usuario, REFRESH, duracionRefresh);
    }

    public Duration getDuracionRefresh() {
        return duracionRefresh;
    }

    private String crear(Usuario usuario, String tipo, Duration duracion) {
        Date ahora = new Date();
        return Jwts.builder()
                .subject(usuario.getId().toString())
                .claim("tipo", tipo)
                .claim("rol", usuario.getRol().name())
                .claim("version", usuario.getVersionToken())
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + duracion.toMillis()))
                .signWith(clave)
                .compact();
    }

    // Revisa firma, vencimiento, tipo y version. El usuario (y su rol) siempre se lee de la base
    public Optional<Usuario> validar(String token, String tipo) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        try {
            Claims datos = Jwts.parser().verifyWith(clave).build().parseSignedClaims(token).getPayload();
            if (!tipo.equals(datos.get("tipo", String.class))) {
                return Optional.empty();
            }
            return usuarioRepository.findById(Long.valueOf(datos.getSubject()))
                    .filter(u -> u.getVersionToken().equals(datos.get("version", Integer.class)));
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
