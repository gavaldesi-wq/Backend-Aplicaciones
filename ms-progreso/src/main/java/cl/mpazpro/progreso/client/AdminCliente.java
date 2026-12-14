package cl.mpazpro.progreso.client;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.server.ResponseStatusException;

/**
 * Consulta a ms-admin los estudiantes con matrícula activa en un curso.
 * Reenvía el JWT del docente: ms-admin valida que el curso sea suyo.
 */
@Component
public class AdminCliente {

    private final RestClient cliente;

    public AdminCliente(@Value("${mpaz.admin.url}") String baseUrl) {
        this.cliente = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    /**
     * Ids de los estudiantes activos matriculados en el curso.
     * Si el curso no existe o no es del docente, devuelve un conjunto vacío.
     */
    public Set<Long> estudiantesDelCurso(Long cursoId) {
        try {
            Map<String, Object> pagina = cliente.get()
                    .uri("/api/v1/docente/estudiantes?cursoId={id}&tamano=100", cursoId)
                    .header(HttpHeaders.AUTHORIZATION, tokenActual())
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() { });

            Set<Long> ids = new LinkedHashSet<>();
            if (pagina != null && pagina.get("items") instanceof List<?> items) {
                for (Object item : items) {
                    if (item instanceof Map<?, ?> estudiante
                            && estudiante.get("id") instanceof Number id) {
                        ids.add(id.longValue());
                    }
                }
            }
            return ids;
        } catch (RestClientResponseException ex) {
            int codigo = ex.getStatusCode().value();
            if (codigo == 403 || codigo == 404) {
                return Set.of();
            }
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "No se pudo consultar los estudiantes del curso"
            );
        } catch (RestClientException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "No se pudo consultar los estudiantes del curso"
            );
        }
    }

    private String tokenActual() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes atributos) {
            String token = atributos.getRequest().getHeader(HttpHeaders.AUTHORIZATION);
            if (token != null && !token.isBlank()) {
                return token;
            }
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesion no valida");
    }
}
