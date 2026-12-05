BEGIN;
LOCK TABLE productos IN SHARE ROW EXCLUSIVE MODE;
ALTER TABLE productos ADD COLUMN IF NOT EXISTS codigo text;
ALTER TABLE productos ADD COLUMN IF NOT EXISTS stock_critico bigint DEFAULT 5;
UPDATE productos SET codigo = 'LUG-' || id WHERE codigo IS NULL OR btrim(codigo) = '';
UPDATE productos SET stock_critico = 5 WHERE stock_critico IS NULL;
ALTER TABLE productos ALTER COLUMN codigo SET NOT NULL;
ALTER TABLE productos ALTER COLUMN codigo SET DEFAULT ('LUG-' || gen_random_uuid()::text);
ALTER TABLE productos ALTER COLUMN stock_critico SET DEFAULT 5;
ALTER TABLE productos ALTER COLUMN stock_critico SET NOT NULL;
CREATE UNIQUE INDEX IF NOT EXISTS productos_codigo_unico ON productos (lower(codigo));
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conrelid = 'productos'::regclass AND conname = 'productos_stock_critico_valido') THEN
        ALTER TABLE productos ADD CONSTRAINT productos_stock_critico_valido CHECK (stock_critico >= 0);
    END IF;
END $$;
COMMIT;
