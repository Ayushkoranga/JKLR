-- Database updates required for Save as Draft functionality

-- Add status and created_by to khewat_quantum
ALTER TABLE khewat_quantum ADD COLUMN status VARCHAR(20) DEFAULT 'SUBMITTED';
ALTER TABLE khewat_quantum ADD COLUMN created_by VARCHAR(255);

-- Add status and created_by to khata_quantum
ALTER TABLE khata_quantum ADD COLUMN status VARCHAR(20) DEFAULT 'SUBMITTED';
ALTER TABLE khata_quantum ADD COLUMN created_by VARCHAR(255);

-- Add status to soil_mutation_type (created_by already exists)
ALTER TABLE soil_mutation_type ADD COLUMN status VARCHAR(20) DEFAULT 'SUBMITTED';

-- Add status to soil_type (created_by already exists)
ALTER TABLE soil_type ADD COLUMN status VARCHAR(20) DEFAULT 'SUBMITTED';

-- Add status to mutation_type (created_by already exists)
ALTER TABLE mutation_type ADD COLUMN status VARCHAR(20) DEFAULT 'SUBMITTED';

-- Drop unique constraints to allow both DRAFT and SUBMITTED versions
ALTER TABLE khewat_quantum DROP CONSTRAINT IF EXISTS ux_khewat_quantum;
ALTER TABLE khata_quantum DROP CONSTRAINT IF EXISTS ux_khata_quantum;
