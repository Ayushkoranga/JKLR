-- FOR LEGACY RECORDS

-- CREATE FARMID BY DEFAULT
ALTER TABLE jm_khasra_detail
ADD COLUMN farm_id VARCHAR(14) DEFAULT 'JK' || LPAD(CAST(FLOOR(random() * 1000000000000) AS TEXT), 12, '0');

-- FIND DUPICATE FARMIDS IF ANY
SELECT farm_id, COUNT(*)
FROM jm_khasra_detail
GROUP BY farm_id
HAVING COUNT(*) > 1;

-- UPDATE DUPLICATE FARMIDS IF ANY
WITH duplicate_farm_ids AS (
    SELECT farm_id
    FROM jm_khasra_detail
    GROUP BY farm_id
    HAVING COUNT(*) > 1
)
UPDATE jm_khasra_detail
SET farm_id = 'JK' || LPAD(CAST(FLOOR(random() * 1000000000000) AS TEXT), 12, '0')
WHERE farm_id IN (SELECT farm_id FROM duplicate_farm_ids);

-- CREATE CONTRAINT ON FARMID COLUMN
ALTER TABLE jm_khasra_detail
ADD CONSTRAINT unique_farm_id UNIQUE (farm_id);

-- CREATE INDEX ON FARMID IF NOT EXISTS
CREATE INDEX IF NOT EXISTS idx_farm_id ON jm_khasra_detail(farm_id);

-- CREATE TRIGGER FUNCTION FOR GENERATING UNIQUE FARMID - FOR NEW RECORDS
CREATE OR REPLACE FUNCTION regenerate_farm_id() 
RETURNS TRIGGER AS $$
BEGIN
   LOOP
      NEW.farm_id := 'JK' || LPAD(CAST(FLOOR(random() * 1000000000000) AS TEXT), 12, '0');
      EXIT WHEN NOT EXISTS (SELECT 1 FROM jm_khasra_detail WHERE farm_id = NEW.farm_id);
   END LOOP;
   RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- CREATE TRIGGER FOR FUTURE INSERTIONS
CREATE TRIGGER before_insert_farm_id
BEFORE INSERT ON jm_khasra_detail
FOR EACH ROW
EXECUTE FUNCTION regenerate_farm_id();