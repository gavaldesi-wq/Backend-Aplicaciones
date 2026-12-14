package cl.mpazpro.admin.controller;

import cl.mpazpro.admin.dto.CuentaDTOs.PerfilDTO;
import cl.mpazpro.admin.dto.CuentaDTOs.PreguntaDTO;
import cl.mpazpro.admin.dto.CuentaDTOs.RecuperacionDTO;
import cl.mpazpro.admin.dto.CuentaDTOs.RegistroDTO;
import cl.mpazpro.admin.dto.CuentaDTOs.SolicitudPreguntaDTO;
import cl.mpazpro.admin.dto.UsuarioDTO;
import cl.mpazpro.admin.service.CuentaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * Cuenta propia. Registro y recuperación son públicos;
 * el perfil exige un JWT válido (cualquier rol).
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class CuentaController {

    private final CuentaService cuentaService;

    @PostMapping("/registro")
    public ResponseEntity<UsuarioDTO> registrar(@Valid @RequestBody RegistroDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cuentaService.registrar(dto));
    }

    @PostMapping("/recuperacion/pregunta")
    public ResponseEntity<PreguntaDTO> pregunta(
            @Valid @RequestBody SolicitudPreguntaDTO dto) {
        return ResponseEntity.ok(cuentaService.obtenerPregunta(dto.getCodigoUsuario()));
    }

    @PostMapping("/recuperacion")
    public ResponseEntity<Void> recuperar(@Valid @RequestBody RecuperacionDTO dto) {
        cuentaService.recuperar(dto);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/perfil")
    public ResponseEntity<UsuarioDTO> actualizarPerfil(
            @Valid @RequestBody PerfilDTO dto,
            Authentication autenticacion) {
        return ResponseEntity.ok(
                cuentaService.actualizarPerfil(autenticacion.getName(), dto));
    }
}
