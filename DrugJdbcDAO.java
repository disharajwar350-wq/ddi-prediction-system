package com.ddi.jdbc;

import com.ddi.entity.Drug;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class DrugJdbcDAO {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public int countDrugs() {
        String sql = "SELECT COUNT(*) FROM drug";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
        return count != null ? count : 0;
    }

    public List<Drug> searchDrugs(String keyword) {
        String sql = "SELECT * FROM drug WHERE name LIKE ?";
        return jdbcTemplate.query(sql, new DrugRowMapper(), "%" + keyword + "%");
    }

    private static class DrugRowMapper implements RowMapper<Drug> {
        @Override
        public Drug mapRow(ResultSet rs, int rowNum) throws SQLException {
            Drug drug = new Drug();
            drug.setId(rs.getLong("id"));
            drug.setDrugbankId(rs.getString("drugbank_id"));
            drug.setName(rs.getString("name"));
            drug.setDrugGroups(rs.getString("drug_groups"));
            drug.setFormula(rs.getString("formula"));

            // FIXED: handle null properly — rs.wasNull() checks if last read was NULL
            double mw = rs.getDouble("mol_weight");
            drug.setMolWeight(rs.wasNull() ? null : mw);

            return drug;
        }
    }
}