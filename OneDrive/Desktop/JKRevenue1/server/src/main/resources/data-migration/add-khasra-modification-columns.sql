
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 
        FROM information_schema.columns 
        WHERE table_name='jm_khasra_detail' AND column_name='modification_createdby'
    ) THEN
        ALTER TABLE jm_khasra_detail RENAME COLUMN modification_createdby TO modification_created_by;
    END IF;
END $$;

ALTER TABLE jm_khasra_detail
ADD COLUMN IF NOT EXISTS modification_status VARCHAR(20),
ADD COLUMN IF NOT EXISTS modification_created_by VARCHAR(255),
ADD COLUMN IF NOT EXISTS update_by VARCHAR(10),
ADD COLUMN IF NOT EXISTS update_date TIMESTAMP WITHOUT TIME ZONE;
