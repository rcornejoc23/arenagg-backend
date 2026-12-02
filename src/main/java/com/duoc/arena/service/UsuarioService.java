package com.duoc.arena.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import com.duoc.arena.entity.*;
import com.duoc.arena.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Usuario> getAll() {
        return usuarioRepository.findAll();
    }

    public Usuario getById(Long id) {
        return usuarioRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe un usuario con id " + id));
    }

    public Usuario create(Usuario datos) {
        validarPassword(datos.getPassword());
        Usuario usuario = new Usuario();
        usuario.setPassword(passwordEncoder.encode(datos.getPassword()));
        copiar(datos, usuario);
        return usuarioRepository.save(usuario);
    }

    // La contrasena solo cambia si viene en el body; al cambiarla se invalidan los tokens
    public Usuario update(Long id, Usuario datos, Usuario admin) {
        Usuario existente = getById(id);
        if (admin.getId().equals(id) && datos.getRol() != Rol.ADMIN) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No puede quitarse su propio rol de administrador");
        }
        if (datos.getPassword() != null && !datos.getPassword().isEmpty()) {
            validarPassword(datos.getPassword());
            existente.setPassword(passwordEncoder.encode(datos.getPassword()));
            existente.setVersionToken(existente.getVersionToken() + 1);
        }
        copiar(datos, existente);
        return usuarioRepository.save(existente);
    }

    public void delete(Long id, Usuario admin) {
        Usuario usuario = getById(id);
        if (admin.getId().equals(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No puede eliminar su propia cuenta");
        }
        usuarioRepository.delete(usuario);
    }

    private void copiar(Usuario datos, Usuario usuario) {
        String correo = datos.getCorreo().trim().toLowerCase(Locale.ROOT);
        usuarioRepository.findByCorreo(correo).ifPresent(otro -> {
            if (!otro.getId().equals(usuario.getId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya esta registrado");
            }
        });
        usuario.setNombre(datos.getNombre().trim());
        usuario.setCorreo(correo);
        usuario.setRol(datos.getRol());
    }

    private void validarPassword(String password) {
        if (password == null || password.isBlank() || password.length() < 4 || password.length() > 20) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contrasena debe tener entre 4 y 20 caracteres");
        }
    }
}
