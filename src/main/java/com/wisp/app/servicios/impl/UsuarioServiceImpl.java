package com.wisp.app.servicios.impl;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.wisp.app.entity.Usuario;
import com.wisp.app.repository.UsuarioRepository;
import com.wisp.app.servicios.UsuarioService;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioServiceImpl(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public Usuario guardarUsuario(Usuario usuario) {

        // Validar que el username sea único
        String username = usuario.getUsername();

        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre de usuario es obligatorio.");
        }

        if (!"ADMIN".equals(usuario.getRole()) && !"Tecnico".equals(usuario.getRole())) {
            throw new IllegalArgumentException("El rol seleccionado no es válido.");
        }

        if (usuarioRepository.existsByUsername(username)) {
            Usuario existente = usuarioRepository
                    .findByUsername(username)
                    .orElse(null);

            // Permitir conservar el username del mismo usuario al editar
            if (existente != null
                    && !java.util.Objects.equals(
                            existente.getId(), usuario.getId())) {
                throw new IllegalArgumentException(
                        "El nombre de usuario ya está registrado.");
            }
        }

        // Edición: recuperar el usuario existente
        if (usuario.getId() != null) {
            Usuario existente = usuarioRepository
                    .findById(usuario.getId().longValue())
                    .orElseThrow(() ->
                            new IllegalArgumentException("Usuario no encontrado"));

            if ("ADMIN".equals(existente.getRole()) && !"ADMIN".equals(usuario.getRole())) {
                comprobarOtroAdministrador();
            }

            existente.setUsername(usuario.getUsername());
            existente.setRole(usuario.getRole());

            // Solo cambiar la contraseña si se ingresó una nueva
            if (usuario.getPassword() != null
                    && !usuario.getPassword().isBlank()) {
                existente.setPassword(
                        passwordEncoder.encode(usuario.getPassword()));
            }

            return usuarioRepository.save(existente);
        }

        // Creación: la contraseña es obligatoria
        if (usuario.getPassword() == null
                || usuario.getPassword().isBlank()) {
            throw new IllegalArgumentException(
                    "La contraseña es obligatoria al crear un usuario");
        }

        usuario.setPassword(
                passwordEncoder.encode(usuario.getPassword()));

        return usuarioRepository.save(usuario);
    }

    @Override
    public java.util.List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }

    @Override
    public Usuario obtenerUsuarioPorId(Long id) {
        return usuarioRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public void eliminarUsuario(Long id) {
        Usuario existente = usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado."));
        if ("ADMIN".equals(existente.getRole())) {
            comprobarOtroAdministrador();
        }
        usuarioRepository.delete(existente);
    }

    private void comprobarOtroAdministrador() {
        if (usuarioRepository.bloquearAdministradores().size() <= 1) {
            throw new IllegalArgumentException("Debe permanecer al menos un administrador.");
        }
    }
}
