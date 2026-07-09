-- Migración de Base de Datos: Foro Cultural CedArte
-- Agrega columna 'activo' para eliminados lógicos / soft deletes

USE `foro`;

-- 1. Agregar columna 'activo' a la tabla 'alumnos'
ALTER TABLE `alumnos`
  ADD COLUMN `activo` TINYINT(1) DEFAULT 1 NOT NULL;

-- 2. Agregar columna 'activo' a la tabla 'clases'
ALTER TABLE `clases`
  ADD COLUMN `activo` TINYINT(1) DEFAULT 1 NOT NULL;

-- 3. Agregar columna 'activo' a la tabla 'profesores'
ALTER TABLE `profesores`
  ADD COLUMN `activo` TINYINT(1) DEFAULT 1 NOT NULL;
