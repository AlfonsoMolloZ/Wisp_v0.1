package com.wisp.app.servicios.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.List;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.wisp.app.entity.Usuario;
import com.wisp.app.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceImplTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private UsuarioServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new UsuarioServiceImpl(usuarioRepository, passwordEncoder);
    }

    @Test
    void creaUsuarioConPasswordEncriptada() {
        Usuario usuario = usuario("ana", "secreta", "ADMIN");
        when(usuarioRepository.existsByUsername("ana")).thenReturn(false);
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario guardado = service.guardarUsuario(usuario);

        assertThat(guardado.getPassword()).isNotEqualTo("secreta");
        assertThat(passwordEncoder.matches("secreta", guardado.getPassword())).isTrue();
    }

    @Test
    void rechazaCreacionSinPassword() {
        Usuario usuario = usuario("ana", " ", "ADMIN");

        assertThatThrownBy(() -> service.guardarUsuario(usuario))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("contraseña");
    }

    @Test
    void conservaPasswordAlEditarSinNuevaPassword() {
        Usuario existente = usuario("ana", "hash-viejo", "Tecnico");
        existente.setId(7);
        Usuario cambios = usuario("ana", "", "ADMIN");
        cambios.setId(7);

        when(usuarioRepository.existsByUsername("ana")).thenReturn(true);
        when(usuarioRepository.findByUsername("ana")).thenReturn(Optional.of(existente));
        when(usuarioRepository.findById(7L)).thenReturn(Optional.of(existente));
        when(usuarioRepository.save(existente)).thenReturn(existente);

        Usuario guardado = service.guardarUsuario(cambios);

        assertThat(guardado.getPassword()).isEqualTo("hash-viejo");
        assertThat(guardado.getRole()).isEqualTo("ADMIN");
    }

    @Test
    void rechazaUsernameDeOtroUsuario() {
        Usuario existente = usuario("ana", "hash", "Tecnico");
        existente.setId(7);
        Usuario cambios = usuario("ana", "nueva", "ADMIN");
        cambios.setId(8);

        when(usuarioRepository.existsByUsername("ana")).thenReturn(true);
        when(usuarioRepository.findByUsername("ana")).thenReturn(Optional.of(existente));

        assertThatThrownBy(() -> service.guardarUsuario(cambios))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("ya está registrado");
    }

    @Test
    void noEliminaUltimoAdministrador() {
        Usuario admin = usuario("admin", "hash", "ADMIN");
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(admin));
        when(usuarioRepository.bloquearAdministradores()).thenReturn(List.of(admin));

        assertThatThrownBy(() -> service.eliminarUsuario(1L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("administrador");
        verify(usuarioRepository, never()).delete(any(Usuario.class));
    }

    @Test
    void permiteEliminarAdministradorSiQuedaOtro() {
        Usuario admin = usuario("admin", "hash", "ADMIN");
        Usuario otro = usuario("otro", "hash", "ADMIN");
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(admin));
        when(usuarioRepository.bloquearAdministradores()).thenReturn(List.of(admin, otro));

        service.eliminarUsuario(1L);

        verify(usuarioRepository).delete(admin);
    }

    @Test
    void impideCambiarRolDelUltimoAdministrador() {
        Usuario admin = usuario("admin", "hash", "ADMIN");
        admin.setId(1);
        Usuario cambios = usuario("admin", "", "Tecnico");
        cambios.setId(1);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(admin));
        when(usuarioRepository.bloquearAdministradores()).thenReturn(List.of(admin));

        assertThatThrownBy(() -> service.guardarUsuario(cambios))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("administrador");
        assertThat(admin.getRole()).isEqualTo("ADMIN");
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void rechazaRolNoReconocido() {
        assertThatThrownBy(() -> service.guardarUsuario(usuario("ana", "secreta", "Otro")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("rol");
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    private Usuario usuario(String username, String password, String role) {
        Usuario usuario = new Usuario();
        usuario.setUsername(username);
        usuario.setPassword(password);
        usuario.setRole(role);
        return usuario;
    }
}
