package cl.mpazpro.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** DTOs del flujo de cuenta propia: registro, recuperación y perfil. */
public final class CuentaDTOs {

    private CuentaDTOs() {
    }

    /** Auto-registro público. Siempre crea una cuenta ESTUDIANTE. */
    @Data
    public static class RegistroDTO {

        @NotBlank
        @Pattern(regexp = "^[A-Za-z0-9]{3,30}$",
                message = "Solo letras y números (3 a 30)")
        private String codigoUsuario;

        @NotBlank
        @Size(min = 3, max = 150)
        private String nombreCompleto;

        @NotBlank
        @Size(min = 8, max = 72)
        private String clave;

        @NotBlank
        @Size(max = 150)
        private String preguntaSeguridad;

        @NotBlank
        @Size(min = 2, max = 100)
        private String respuestaSeguridad;
    }

    @Data
    public static class SolicitudPreguntaDTO {

        @NotBlank
        private String codigoUsuario;
    }

    @Data
    public static class PreguntaDTO {

        private final String codigoUsuario;
        private final String preguntaSeguridad;
    }

    @Data
    public static class RecuperacionDTO {

        @NotBlank
        private String codigoUsuario;

        @NotBlank
        private String respuestaSeguridad;

        @NotBlank
        @Size(min = 8, max = 72)
        private String nuevaClave;
    }

    /**
     * Edición del propio perfil. Los campos nulos no se modifican.
     * Cambiar la clave o la pregunta exige la clave actual.
     */
    @Data
    public static class PerfilDTO {

        @Size(min = 3, max = 150)
        private String nombreCompleto;

        private String claveActual;

        @Size(min = 8, max = 72)
        private String nuevaClave;

        @Size(max = 150)
        private String preguntaSeguridad;

        @Size(min = 2, max = 100)
        private String respuestaSeguridad;
    }
}
