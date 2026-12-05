BEGIN;
LOCK TABLE usuarios IN SHARE ROW EXCLUSIVE MODE;
DO $$
DECLARE restriccion record;
BEGIN
    FOR restriccion IN
        SELECT conname FROM pg_constraint
        WHERE conrelid = 'usuarios'::regclass AND contype = 'c'
          AND conkey = ARRAY[(SELECT attnum FROM pg_attribute
              WHERE attrelid = 'usuarios'::regclass AND attname = 'rol')]::smallint[]
          AND pg_get_constraintdef(oid) LIKE '%ADMINISTRADOR%'
          AND pg_get_constraintdef(oid) LIKE '%CLIENTE%'
    LOOP
        EXECUTE format('ALTER TABLE usuarios DROP CONSTRAINT %I', restriccion.conname);
    END LOOP;
END $$;
ALTER TABLE usuarios ADD CONSTRAINT usuarios_roles_permitidos
    CHECK (rol IN ('ADMINISTRADOR', 'VENDEDOR', 'CLIENTE'));
COMMIT;
