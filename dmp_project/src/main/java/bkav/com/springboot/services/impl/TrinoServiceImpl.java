package bkav.com.springboot.services.impl;

import bkav.com.springboot.ResHelper.TrinoQueryResult;
import bkav.com.springboot.ResHelper.TrinoResponse;
import bkav.com.springboot.helper.PropsUtil;
import bkav.com.springboot.models.Dto.TrinoDto.*;
import bkav.com.springboot.payload.request.CatalogRequest;
import bkav.com.springboot.services.TrinoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.sql.SQLException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;

@Service
public class TrinoServiceImpl implements TrinoService {

    @Autowired
    private  TrinoClient trino;
    @Autowired
    private RestTemplate restTemplate;

    @Override
    public ResponseEntity<String> createCatalog(CatalogRequest request) {
        String trinoUrl =  PropsUtil.get("trinoUrl")+"/v1/statement";
        String createSql = buildCreateCatalogSql(request);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_PLAIN);
        headers.set("Authorization", "Basic YWRtaW46");

        HttpEntity<String> entity = new HttpEntity<>(createSql, headers);

        ResponseEntity<TrinoResponse> response =    restTemplate.exchange(trinoUrl, HttpMethod.POST, entity, TrinoResponse.class);
        TrinoResponse trinoRes = response.getBody();
        while (trinoRes.getNextUri() != null) {
            try {
                Thread.sleep(500); // Delay 500ms mỗi lần gọi tiếp
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            response = restTemplate.exchange(
                    trinoRes.getNextUri(),
                    HttpMethod.GET,
                    new HttpEntity<>(headers),
                    TrinoResponse.class
            );

            trinoRes = response.getBody();

            // Nếu trạng thái đã xong
            if (trinoRes.getStats() != null) {
                String state = trinoRes.getStats().getState();

                if ("FINISHED".equalsIgnoreCase(state)) {
                    break;
                }

                if ("FAILED".equalsIgnoreCase(state)) {
                    return ResponseEntity.internalServerError().body("Có lõi khi tạo mới Catalogs .");
                }
            }
        }
        return ResponseEntity.ok("Tạo mới catalogs thành công.");
    }

    @Override
    public ResponseEntity<?> execQuery(ExecuteQueryDto query) {
        String sql = query.getQuery();
        String trinoUrl = PropsUtil.get("trinoUrl") + "/v1/statement";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_PLAIN);
        headers.set("Authorization", "Basic YWRtaW46");

        HttpEntity<String> entity = new HttpEntity<>(sql, headers);

        ResponseEntity<TrinoResponse> response = restTemplate.exchange(
                trinoUrl,
                HttpMethod.POST,
                entity,
                TrinoResponse.class
        );

        TrinoResponse trinoRes = response.getBody();
        if (trinoRes == null) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Empty response from Trino");
        }

        List<List<Object>> finalData = null;
        int maxRetries = 20;
        int attempts = 0;

        while (trinoRes.getNextUri() != null && attempts < maxRetries) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }

            response = restTemplate.exchange(
                    trinoRes.getNextUri(),
                    HttpMethod.GET,
                    new HttpEntity<>(headers),
                    TrinoResponse.class
            );

            trinoRes = response.getBody();
            attempts++;

            if (trinoRes == null) break;

            // 👇 In log
            System.out.println("Lần gọi thứ " + attempts);
            System.out.println("Next URI: " + trinoRes.getNextUri());
            System.out.println("State: " + trinoRes.getStats().getState());
            System.out.println("Data: " + trinoRes.getData());

            if (trinoRes.getData() != null) {
                finalData = trinoRes.getData(); // 👈 giữ lại data nếu có
            }

            String state = trinoRes.getStats() != null ? trinoRes.getStats().getState() : null;

            if ("FAILED".equalsIgnoreCase(state)) {
                TrinoQueryResult errorResult = new TrinoQueryResult();
                errorResult.setState("FAILED");
//                errorResult.setError(trinoRes.getError());
                errorResult.setMessage("Query failed");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResult);
            }

            if ("FINISHED".equalsIgnoreCase(state)) {
                // Nếu kết thúc mà không còn nextUri -> thoát luôn
                break;
            }
        }

        TrinoQueryResult result = new TrinoQueryResult();
        result.setId(trinoRes.getId());
        result.setState(trinoRes.getStats().getState());
        result.setUpdateType(trinoRes.getUpdateType());
        result.setInfoUri(trinoRes.getInfoUri());
        result.setColumns(trinoRes.getColumns());
        result.setData(finalData); // 👈 dùng data đã lưu
        result.setMessage("Query finished successfully");

        return ResponseEntity.ok(result);
    }

    @Override
    public List<String> listSchemasByCatalog(String catalog) throws SQLException {
        String sql = "SELECT schema_name FROM \"" + catalog + "\".information_schema.schemata " +
                "ORDER BY schema_name";
        return trino.query(sql, rs -> {
            List<String> out = new ArrayList<>();
            try {
                while (rs.next()) out.add(rs.getString(1));
            } catch (Exception ignore) {}
            return out;
        });
    }

    private String buildCreateCatalogSql(CatalogRequest request) {
        StringBuilder sb = new StringBuilder();
        sb.append("CREATE CATALOG ")
                .append(request.getCatalogName())
                .append(" USING ")
                .append(request.getType())
                .append(" WITH (");

        int i = 0;
        for (Map.Entry<String, String> entry : request.getProperties().entrySet()) {
            sb.append(String.format(" \"%s\" = '%s'", entry.getKey(), entry.getValue()));
            if (++i < request.getProperties().size()) {
                sb.append(", ");
            }
        }

        sb.append(" )");
        return sb.toString();
    }

    public static void main(String[] args) throws Exception {
        Class.forName("io.trino.jdbc.TrinoDriver");
        String url = "jdbc:trino://10.2.22.196:8080";
        Properties p = new Properties();
        p.setProperty("user","admin");
        p.setProperty("source","ping-test");
        try (java.sql.Connection c = java.sql.DriverManager.getConnection(url, p);
             java.sql.Statement st = c.createStatement();
             java.sql.ResultSet rs = st.executeQuery("SELECT 1")) {
            System.out.println("OK: has row? " + rs.next());
        }
    }


    // Quote identifier an toàn cho catalog/schema/table có ký tự đặc biệt
    private String q(String ident) {
        if (ident == null) return null;
        return "\"" + ident.replace("\"", "\"\"") + "\"";
    }

    // Danh sách table trong 1 schema
    public List<TableDto> listTables(String catalog, String schema) throws SQLException {
        String sql =
                "SELECT table_name, table_type " +
                        "FROM " + q(catalog) + ".information_schema.tables " +
                        "WHERE table_schema = '" + schema.replace("'", "''") + "' " +
                        "ORDER BY table_name";

        return trino.query(sql, rs -> {
            List<TableDto> out = new ArrayList<>();
            try {
                while (rs.next()) {
                    out.add(new TableDto(rs.getString(1), rs.getString(2)));
                }
            } catch (Exception ignored) {}
            return out;
        });
    }

    // Danh sách field/column của 1 table
    public List<FieldDto> listFields(String catalog, String schema, String table) throws SQLException {
        String sql =
                "SELECT column_name, data_type, ordinal_position " +
                        "FROM " + q(catalog) + ".information_schema.columns " +
                        "WHERE table_schema = '" + schema.replace("'", "''") + "' " +
                        "AND table_name = '" + table.replace("'", "''") + "' " +
                        "ORDER BY ordinal_position";

        return trino.query(sql, rs -> {
            List<FieldDto> out = new ArrayList<>();
            try {
                while (rs.next()) {
                    out.add(new FieldDto(rs.getString(1), rs.getString(2), rs.getInt(3)));
                }
            } catch (Exception ignored) {}
            return out;
        });
    }


}
