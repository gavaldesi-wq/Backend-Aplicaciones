package cl.mpazpro.admin.service;

import cl.mpazpro.admin.dto.CuentaDTOs.PerfilDTO;
import cl.mpazpro.admin.dto.CuentaDTOs.PreguntaDTO;
import cl.mpazpro.admin.dto.CuentaDTOs.RecuperacionDTO;
import cl.mpazpro.admin.dto.CuentaDTOs.RegistroDTO;
import cl.mpazpro.admin.dto.UsuarioDTO;
import cl.mpazpro.admin.model.Rol;
import cl.mpazpro.admin.model.Usuario;
import cl.mpazpro.admin.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

/** Operaciones que un usuario hace sobre su propia cuenta. */
@Service
@RequiredArgsConstructor
public class CuentaService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UsuarioDTO registrar(RegistroDTO dto) {
        String codigo = normalizarCodigo(dto.getCodigoUsuario());

        if (usuarioRepository.existsByCodigoUsuarioIgnoreCase(codigo)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "El codigo de usuario ya existe");
        }

        Usuario usuario = new Usuario();
        usuario.setCodigoUsuario(codigo);
        usuario.setNombreCompleto(dto.getNombreCompleto().trim());
        usuario.setClaveHash(passwordEncoder.encode(dto.getClave()));
        // El registro público solo crea estudiantes; los demás roles los crea ADMIN.
        usuario.setRol(Rol.ESTUDIANTE);
        usuario.setActivo(true);
        usuario.setPreguntaSeguridad(dto.getPreguntaSeguridad().trim());
        usuario.setRespuestaHash(
                passwordEncoder.encode(normalizarRespuesta(dto.getRespuestaSeguridad())));

        return UsuarioDTO.fromModel(usuarioRepository.save(usuario));
    }

    public PreguntaDTO obtenerPregunta(String codigoUsuario) {
        Usuario usuario = buscarParaRecuperar(codigoUsuario);
        return new PreguntaDTO(usuario.getCodigoUsuario(), usuario.getPreguntaSeguridad());
    }

    @Transactional
    public void recuperar(RecuperacionDTO dto) {
        Usuario usuario = buscarParaRecuperar(dto.getCodigoUsuario());

        boolean respuestaCorrecta = passwordEncoder.matches(
                normalizarRespuesta(dto.getRespuestaSeguridad()),
                usuario.getRespuestaHash());

        if (!respuestaCorrecta) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Respuesta de seguridad incorrecta");
        }

        usuario.setClaveHash(passwordEncoder.encode(dto.getNuevaClave()));
        usuarioRepository.save(usuario);
    }

    @Transactional
    public UsuarioDTO actualizarPerfil(String codigoSolicitante, PerfilDTO dto) {
        Usuario usuario = usuarioRepository
                .findByCodigoUsuarioIgnoreCase(codigoSolicitante)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        boolean cambiaClave = tieneTexto(dto.getNuevaClave());
        boolean cambiaPregunta = tieneTexto(dto.getPreguntaSeguridad())
                || tieneTexto(dto.getRespuestaSeguridad());

        if (cambiaPregunta && !(tieneTexto(dto.getPreguntaSeguridad())
                && tieneTexto(dto.getRespuestaSeguridad()))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Indica la pregunta y su respuesta");
        }

        // Los cambios sensibles exigen confirmar la clave actual.
        if ((cambiaClave || cambiaPregunta)
                && (!tieneTexto(dto.getClaveActual())
                || !passwordEncoder.matches(dto.getClaveActual(), usuario.getClaveHash()))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "La clave actual no es correcta");
        }

        if (tieneTexto(dto.getNombreCompleto())) {
            usuario.setNombreCompleto(dto.getNombreCompleto().trim());
        }
        if (cambiaClave) {
            usuario.setClaveHash(passwordEncoder.encode(dto.getNuevaClave()));
        }
        if (cambiaPregunta) {
            usuario.setPreguntaSeguridad(dto.getPreguntaSeguridad().trim());
            usuario.setRespuestaHash(
                    passwordEncoder.encode(normalizarRespuesta(dto.getRespuestaSeguridad())));
        }

        return UsuarioDTO.fromModel(usuarioRepository.save(usuario));
    }

    private Usuario buscarParaRecuperar(String codigoUsuario) {
        Usuario usuario = usuarioRepository
                .findByCodigoUsuarioIgnoreCase(normalizarCodigo(codigoUsuario))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Usuario deshabilitado");
        }
        if (usuario.getRespuestaHash() == null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "La cuenta no tiene pregunta de seguridad");
        }
        return usuario;
    }

    private static boolean tieneTexto(String valor) {
        return valor != null && !valor.isBlank();
    }

    private static String normalizarCodigo(String codigo) {
        return codigo.trim().toUpperCase(Locale.ROOT);
    }

    private static String normalizarRespuesta(String respuesta) {
        return respuesta.trim().toLowerCase(Locale.ROOT);
    }
}
