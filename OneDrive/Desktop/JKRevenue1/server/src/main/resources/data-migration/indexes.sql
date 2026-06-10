-- Indexes for users table
CREATE INDEX idx_users_district_id ON users(district_id);
CREATE INDEX idx_users_tehsil_id ON users(tehsil_id);
CREATE INDEX idx_users_village_id ON users(village_id);

-- Indexes for user_roles table
CREATE INDEX idx_user_roles_user_id ON user_roles(user_id);
CREATE INDEX idx_user_roles_role_id ON user_roles(role_id);

-- Indexes for jk_district, jk_tehsil, jk_village tables
CREATE INDEX idx_jk_district_dist_id ON jk_district(dist_id);
CREATE INDEX idx_jk_tehsil_teh_id ON jk_tehsil(teh_id);
CREATE INDEX idx_jk_village_vill_id ON jk_village(vill_id);

-- Indexes for sorting
CREATE INDEX idx_jk_district_dist_name_e ON jk_district(dist_name_e);
CREATE INDEX idx_jk_tehsil_teh_name_e ON jk_tehsil(teh_name_e);
CREATE INDEX idx_jk_village_vill_name_e ON jk_village(vill_name_e);
