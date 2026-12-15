USE alzhecare_report;

-- =====================================================
-- DATOS DE DEMOSTRACIÓN PARA LOS INFORMES
-- Base de datos: alzhecare_report
-- No modifica el proyecto ni la BD original.
-- =====================================================

-- 1. Anonimizar los datos personales de los usuarios.
-- Conservamos sus identificadores y roles.

UPDATE usuario
SET nombre = 'Usuario',
    apellidos = CONCAT('Demostración ', id_usuario),
    correo_electronico = CONCAT(
        'usuario', id_usuario, '@example.test'
    ),
    contrasena_hash = 'NO_UTILIZABLE_EN_INFORMES';

-- 2. Insertar artículos de demostración.

INSERT INTO articulo
(titulo, contenido, fuente, fecha_publicacion, fecha_actualizacion)
SELECT 'Avances recientes en la investigación del Alzheimer',
       'Resumen de los avances científicos y nuevas líneas de investigación.',
       'AlzheCare', '2026-01-15 10:00:00', '2026-01-15 10:00:00'
WHERE NOT EXISTS (SELECT 1 FROM articulo WHERE titulo =
'Avances recientes en la investigación del Alzheimer');

INSERT INTO articulo
(titulo, contenido, fuente, fecha_publicacion, fecha_actualizacion)
SELECT 'Cómo identificar las primeras señales de alerta',
       'Información sobre los primeros cambios cognitivos y conductuales.',
       'AlzheCare', '2026-02-20 11:30:00', '2026-02-20 11:30:00'
WHERE NOT EXISTS (SELECT 1 FROM articulo WHERE titulo =
'Cómo identificar las primeras señales de alerta');

INSERT INTO articulo
(titulo, contenido, fuente, fecha_publicacion, fecha_actualizacion)
SELECT 'La importancia de las rutinas diarias',
       'Recomendaciones para establecer rutinas que faciliten el bienestar.',
       'AlzheCare', '2026-03-12 09:00:00', '2026-03-18 12:00:00'
WHERE NOT EXISTS (SELECT 1 FROM articulo WHERE titulo =
'La importancia de las rutinas diarias');

INSERT INTO articulo
(titulo, contenido, fuente, fecha_publicacion, fecha_actualizacion)
SELECT 'Apoyo emocional para familiares y cuidadores',
       'Orientación sobre bienestar emocional y prevención de sobrecarga.',
       'AlzheCare', '2026-04-08 10:15:00', '2026-04-08 10:15:00'
WHERE NOT EXISTS (SELECT 1 FROM articulo WHERE titulo =
'Apoyo emocional para familiares y cuidadores');

INSERT INTO articulo
(titulo, contenido, fuente, fecha_publicacion, fecha_actualizacion)
SELECT 'Alimentación y hábitos saludables',
       'Consejos generales sobre alimentación equilibrada.',
       'AlzheCare', '2026-05-22 12:00:00', '2026-06-02 09:30:00'
WHERE NOT EXISTS (SELECT 1 FROM articulo WHERE titulo =
'Alimentación y hábitos saludables');

INSERT INTO articulo
(titulo, contenido, fuente, fecha_publicacion, fecha_actualizacion)
SELECT 'Terapias de estimulación cognitiva',
       'Descripción de actividades de estimulación cognitiva.',
       'AlzheCare', '2026-06-17 10:00:00', '2026-06-17 10:00:00'
WHERE NOT EXISTS (SELECT 1 FROM articulo WHERE titulo =
'Terapias de estimulación cognitiva');

INSERT INTO articulo
(titulo, contenido, fuente, fecha_publicacion, fecha_actualizacion)
SELECT 'Cómo adaptar el hogar para mejorar la seguridad',
       'Recomendaciones para adaptar los espacios domésticos.',
       'AlzheCare', '2026-08-05 09:45:00', '2026-08-12 14:00:00'
WHERE NOT EXISTS (SELECT 1 FROM articulo WHERE titulo =
'Cómo adaptar el hogar para mejorar la seguridad');

INSERT INTO articulo
(titulo, contenido, fuente, fecha_publicacion, fecha_actualizacion)
SELECT 'Nuevas iniciativas de apoyo a cuidadores',
       'Información sobre iniciativas y recursos de apoyo.',
       'AlzheCare', '2026-10-14 11:00:00', '2026-10-14 11:00:00'
WHERE NOT EXISTS (SELECT 1 FROM articulo WHERE titulo =
'Nuevas iniciativas de apoyo a cuidadores');

INSERT INTO articulo
(titulo, contenido, fuente, fecha_publicacion, fecha_actualizacion)
SELECT 'Consejos para afrontar los cambios de comportamiento',
       'Orientación sobre cómo comprender y acompañar estos cambios.',
       'AlzheCare', '2026-12-01 10:30:00', '2026-12-05 12:00:00'
WHERE NOT EXISTS (SELECT 1 FROM articulo WHERE titulo =
'Consejos para afrontar los cambios de comportamiento');

-- 3. Crear las relaciones con las categorías existentes.

INSERT INTO articulo_categoria (id_articulo, id_categoria)
SELECT a.id_articulo, c.id_categoria
FROM articulo a
JOIN categoria c ON (
    (a.titulo = 'Avances recientes en la investigación del Alzheimer'
        AND c.nombre IN ('Alzheimer', 'Noticias'))
    OR
    (a.titulo = 'Cómo identificar las primeras señales de alerta'
        AND c.nombre IN ('Alzheimer', 'Síntomas'))
    OR
    (a.titulo = 'La importancia de las rutinas diarias'
        AND c.nombre IN ('Cuidados', 'Familiares y cuidadores'))
    OR
    (a.titulo = 'Apoyo emocional para familiares y cuidadores'
        AND c.nombre IN ('Familiares y cuidadores', 'Cuidados'))
    OR
    (a.titulo = 'Alimentación y hábitos saludables'
        AND c.nombre IN ('Cuidados', 'Alzheimer'))
    OR
    (a.titulo = 'Terapias de estimulación cognitiva'
        AND c.nombre IN ('Tratamientos', 'Alzheimer'))
    OR
    (a.titulo = 'Cómo adaptar el hogar para mejorar la seguridad'
        AND c.nombre IN ('Cuidados', 'Familiares y cuidadores'))
    OR
    (a.titulo = 'Nuevas iniciativas de apoyo a cuidadores'
        AND c.nombre IN ('Noticias', 'Familiares y cuidadores'))
    OR
    (a.titulo = 'Consejos para afrontar los cambios de comportamiento'
        AND c.nombre IN ('Síntomas', 'Cuidados'))
)
WHERE NOT EXISTS (
    SELECT 1
    FROM articulo_categoria ac
    WHERE ac.id_articulo = a.id_articulo
      AND ac.id_categoria = c.id_categoria
);

-- 4. Comprobar los resultados.

SELECT COUNT(*) AS total_articulos FROM articulo;

SELECT COUNT(*) AS total_usuarios FROM usuario;

SELECT
    c.nombre AS categoria,
    COUNT(DISTINCT ac.id_articulo) AS total_articulos
FROM categoria c
LEFT JOIN articulo_categoria ac
    ON ac.id_categoria = c.id_categoria
GROUP BY c.id_categoria, c.nombre
ORDER BY total_articulos DESC;

SELECT
    DATE_FORMAT(fecha_publicacion, '%Y-%m') AS mes,
    COUNT(*) AS publicaciones
FROM articulo
GROUP BY mes
ORDER BY mes;