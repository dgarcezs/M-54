ALTER TABLE holdings
    ADD COLUMN IF NOT EXISTS holding_date date,
    ADD COLUMN IF NOT EXISTS unit_price numeric(19,8),
    ADD COLUMN IF NOT EXISTS total_value numeric(19,2);

UPDATE holdings SET holding_date = updated_at::date WHERE holding_date IS NULL;

ALTER TABLE holdings ALTER COLUMN holding_date SET NOT NULL;

ALTER TABLE holdings DROP CONSTRAINT IF EXISTS holdings_asset_id_key;

ALTER TABLE holdings
    ADD CONSTRAINT holdings_asset_date_key UNIQUE (asset_id, holding_date);
