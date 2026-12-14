-- Cuarto rol: ADMIN (administrador del sistema).
-- Gestiona usuarios, cursos y matrículas; no edita contenido pedagógico.
ALTER TABLE usuario
    MODIFY rol ENUM(
        'UTP',
        'DOCENTE',
        'ESTUDIANTE',
        'ADMIN'
    ) NOT NULL;

-- Usuario demo ADM01 / demo1234 (mismo hash BCrypt de la clave demo).
INSERT INTO usuario
(codigo_usuario, nombre_completo, clave_hash, rol, activo)
VALUES
(
    'ADM01',
    'Administrador Demo',
    '$2y$10$5jzunCgsmMrJwhRDJjBjy.EMOImRxLtL1oIYfmF.slC3QzlxHp/BC',
    'ADMIN',
    b'1'
);
