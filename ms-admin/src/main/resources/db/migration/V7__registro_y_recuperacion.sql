-- Pregunta de seguridad para recuperar la contraseña sin servidor de correo.
-- La respuesta se guarda con BCrypt (normalizada en minúsculas y sin espacios extremos).
ALTER TABLE usuario
    ADD COLUMN pregunta_seguridad VARCHAR(150) NULL,
    ADD COLUMN respuesta_hash VARCHAR(255) NULL;

-- Usuarios demo: pregunta de mascota, respuesta "firulais".
UPDATE usuario
SET pregunta_seguridad = '¿Cuál es el nombre de tu primera mascota?',
    respuesta_hash = '$2b$10$7ePIOce5Co5lBbNvsuhC9OGtzaNRVMJnIRO0OVEYSaaPqLN/i5LlW'
WHERE codigo_usuario IN ('UTP01', 'DOC01', 'EST01', 'ADM01');
