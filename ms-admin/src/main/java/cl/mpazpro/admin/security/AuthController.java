
package cl.mpazpro.admin.security;

import cl.mpazpro.admin.dto.LoginRequestDTO;
import cl.mpazpro.admin.dto.UsuarioDTO;
import cl.mpazpro.admin.repository.UsuarioRepository;
import cl.mpazpro.admin.service.UsuarioService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtProvider jwtProvider;
    private final UsuarioService usuarioService;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${jwt.expiration-ms}")
    private Long expirationMs;

    @PostMapping("/demo-login")
    public ResponseEntity<Map<String, Object>> login(
            @Valid @RequestBody LoginRequestDTO credenciales) {

        String codigoUsuario = credenciales
                .getCodigoUsuario()
                .trim()
                .toUpperCase(Locale.ROOT);

        Authentication autenticacion;

        try {
            autenticacion = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            codigoUsuario,
                            credenciales.getClave()
                    )
            );
        } catch (DisabledException e) {
            // Spring revisa "deshabilitado" antes que la clave. Solo se informa
            // la cuenta deshabilitada si la clave es correcta, para no revelar
            // qué cuentas existen a quien prueba códigos al azar.
            boolean claveCorrecta = usuarioRepository
                    .findByCodigoUsuarioIgnoreCase(codigoUsuario)
                    .map(u -> passwordEncoder.matches(
                            credenciales.getClave(),
                            u.getClaveHash()))
                    .orElse(false);

            if (claveCorrecta) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Usuario deshabilitado"
                );
            }
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Credenciales invalidas"
            );
        } catch (AuthenticationException e) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Credenciales invalidas"
            );
        }

        String token = jwtProvider.generarToken(autenticacion);

        UsuarioDTO usuario = usuarioService.obtenerPorCodigo(
                autenticacion.getName()
        );

        Map<String, Object> respuesta = new HashMap<>();

        respuesta.put("token", token);
        respuesta.put(
                "expiraEn",
                Instant.now().plusMillis(expirationMs).toString()
        );
        respuesta.put("usuario", usuario);

        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/me")
    public ResponseEntity<UsuarioDTO> me(
            Authentication autenticacion) {

        return ResponseEntity.ok(
                usuarioService.obtenerPorCodigo(
                        autenticacion.getName()
                )
        );
    }
}
