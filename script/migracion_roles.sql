-- Migración de una base de datos existente: roles en lugar de "tipo" y
-- contraseñas con hash. Ejecutar una sola vez, conectado a la base tiendasw:
--   psql -U postgres -d tiendasw -f script/migracion_roles.sql
-- (haz antes un respaldo: pg_dump -U postgres tiendasw > respaldo.sql)
BEGIN;

ALTER TABLE usuario ADD COLUMN rol varchar(10);
UPDATE usuario SET rol = CASE tipo WHEN 0 THEN 'ADMIN' ELSE 'CLIENTE' END;
ALTER TABLE usuario ALTER COLUMN rol SET NOT NULL;
ALTER TABLE usuario ADD CONSTRAINT usuario_rol_chk CHECK (rol IN ('ADMIN', 'CLIENTE'));

-- El hash ocupa unos 120 caracteres
ALTER TABLE usuario ALTER COLUMN psswd TYPE varchar(255);

-- Usuarios de ejemplo (contraseña 123456). Cualquier otro usuario que tengas
-- con contraseña en texto plano genera su hash con:
--   java script/HashPassword.java <contraseña>
-- y se actualiza con: UPDATE usuario SET psswd = '<hash>' WHERE clave = '<usuario>';
-- (o bórralo y regístralo de nuevo desde la aplicación).
UPDATE usuario SET psswd = 'PBKDF2WithHmacSHA256:210000:KUEcu8LxqaKUXU1vUkSAN/DwA9qQh8QN5rGeClwh0xI=:FhaQRZBG2BtVjZexpxs7dlRn3MZME1jK8py8hwirYzs=' WHERE clave = 'admin' AND psswd = '123456';
UPDATE usuario SET psswd = 'PBKDF2WithHmacSHA256:210000:XHceMGlohYSYma8+VgU/p62iCKvVoWuUKuZbZvMUfUw=:mqNYSt+oZ3yy/Vln1ccrWKB8nkTAYyLnMacP6CyvfEk=' WHERE clave = 'opp026' AND psswd = '123456';

ALTER TABLE usuario DROP COLUMN tipo;

COMMIT;

-- Revisión: las contraseñas que sigan en texto plano no empiezan con PBKDF2
-- SELECT clave, rol, left(psswd, 12) FROM usuario;
