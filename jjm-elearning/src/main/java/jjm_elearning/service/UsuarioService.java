package jjm_elearning.service;

import jjm_elearning.dto.RegistroDTO;
import jjm_elearning.model.Usuario;
import jjm_elearning.model.Rol;
import jjm_elearning.repository.UsuarioRepository;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Optional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Usuario registrarUsuario(RegistroDTO registro) {

        String correo = registro.getCorreo()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (usuarioRepository.existsByCorreo(correo)) {

            throw new IllegalArgumentException(
                    "El correo electrónico ya está registrado."
            );
        }

        if (!registro.getPassword().equals(
                registro.getConfirmarPassword())) {

            throw new IllegalArgumentException(
                    "Las contraseñas no coinciden."
            );
        }

        if (registro.getPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new IllegalArgumentException(
                    "La contraseña supera el límite permitido."
            );
        }

        Usuario usuario = new Usuario();

        usuario.setNombreCompleto(
                registro.getNombreCompleto().trim()
        );

        usuario.setCorreo(correo);

        usuario.setContrasena(
                passwordEncoder.encode(registro.getPassword())
        );

        usuario.setRol(Rol.ESTUDIANTE);

        usuario.setActivo(true);

        return usuarioRepository.save(usuario);
    }

    public Optional<Usuario> buscarPorCorreo(String correo) {

        return usuarioRepository.findByCorreo(
                correo.trim().toLowerCase(Locale.ROOT)
        );
    }
}