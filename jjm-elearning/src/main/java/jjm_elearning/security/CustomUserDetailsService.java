package jjm_elearning.security;

import jjm_elearning.model.Usuario;
import jjm_elearning.repository.UsuarioRepository;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class CustomUserDetailsService
        implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public CustomUserDetailsService(
            UsuarioRepository usuarioRepository) {

        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String correo)
            throws UsernameNotFoundException {

        Usuario usuario = usuarioRepository
                .findByCorreo(
                    correo.trim().toLowerCase(Locale.ROOT)
                )
                .orElseThrow(() ->
                    new UsernameNotFoundException(
                        "Usuario no encontrado"
                    )
                );

        return User.builder()

                .username(usuario.getCorreo())

                .password(usuario.getContrasena())

                .roles(
                    usuario.getRol() == null
                        ? "ESTUDIANTE"
                        : usuario.getRol().name()
                )

                .disabled(
                    !Boolean.TRUE.equals(usuario.getActivo())
                )

                .build();
    }
}