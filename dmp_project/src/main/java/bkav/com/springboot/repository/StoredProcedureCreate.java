package bkav.com.springboot.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.*;

@Repository
public class StoredProcedureCreate {
    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public StoredProcedureCreate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void createTable(String sql) {
        jdbcTemplate.execute(sql);
    }

    public Map<String, Object> callStoredProcedureWithInputParams(String param1) {
        String sql = "CALL category_create_v1(?, ?, ?)";
        Integer outParam1 = null;
        String outParam2 = null;

        jdbcTemplate.call(connection -> {
            CallableStatement cs = connection.prepareCall(sql);
            cs.registerOutParameter(1, Types.INTEGER);
            cs.registerOutParameter(2, Types.VARCHAR);
            cs.setString(3, param1);


            return cs;
        }, Collections.emptyList());
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("outParam1", outParam1);
        resultMap.put("outParam2", outParam2);
        return resultMap;

    }
//    public Map<String, Object> callStoredProcedureWithInputParams22(String param1) {
//        String sql = "CALL category_create_v1(?, ?, ?)";
//        Integer outParam1 = null;
//        String outParam2 = null;
//
//        Map<String, Object> resultMap = jdbcTemplate.call(connection -> {
//            CallableStatement cs = connection.prepareCall(sql);
//            cs.registerOutParameter(1, Types.INTEGER);
//            cs.registerOutParameter(2, Types.VARCHAR);
//            cs.setString(3, param1);
//
//            cs.execute();
//
//            outParam1 = cs.getInt(1);
//            outParam2 = cs.getString(2);
//
//            Map<String, Object> innerResultMap = new HashMap<>();
//            innerResultMap.put("outParam1", outParam1);
//            innerResultMap.put("outParam2", outParam2);
//
//            return innerResultMap;
//        }, Collections.emptyList());
//
//        return resultMap;
//    }

    public List<Map<String, Object>> getDataTable(String nameTable) {
        System.out.println("nameTable" + nameTable);
        String sql = "SELECT * FROM " + nameTable;
        return jdbcTemplate.query(sql, (rs) -> {
            List<Map<String, Object>> results = new ArrayList<>();

            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                for (int i = 1; i <= columnCount; i++) {
                    String columnName = metaData.getColumnName(i);
                    Object columnValue = rs.getObject(i);
                    row.put(columnName, columnValue);
                }
                results.add(row);
            }

            return results;
        });
    }

    public Map<String, Object> insertDataInTable(Long id, String lsColumn, String lsData) {
        String sql = "CALL category_insert_data(?, ?, ?, ?, ?)";
        System.out.println(lsColumn);
        System.out.println(lsData);
        Integer outParam1 = null;
        String outParam2 = null;

        jdbcTemplate.call(connection -> {
            CallableStatement cs = connection.prepareCall(sql);
            cs.registerOutParameter(1, Types.INTEGER);
            cs.registerOutParameter(2, Types.VARCHAR);
            cs.setInt(3, Math.toIntExact(id));
            cs.setString(4, lsColumn);
            cs.setString(5, lsData);


                return cs;
        }, Collections.emptyList());
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("outParam1", outParam1);
        resultMap.put("outParam2", outParam2);
        return resultMap;

    }

    public Map<String, Object> deleteTable(Long id) {
        String sql = "CALL delete_table(?, ?, ?)";

        Integer outParam1 = null;
        String outParam2 = null;

        jdbcTemplate.call(connection -> {
            CallableStatement cs = connection.prepareCall(sql);
            cs.registerOutParameter(1, Types.INTEGER);
            cs.registerOutParameter(2, Types.VARCHAR);
            cs.setInt(3, Math.toIntExact(id));
            return cs;
        }, Collections.emptyList());
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("outParam1", outParam1);
        resultMap.put("outParam2", outParam2);
        return resultMap;
    }


}
