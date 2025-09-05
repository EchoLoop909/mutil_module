//package bkav.com.springboot.services.impl;
//
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import io.trino.jdbc.$internal.okhttp3.Request;
//import okhttp3.*;
//import io.trino.jdbc.$internal.okhttp3.OkHttpClient;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Service;
//
//import java.nio.charset.StandardCharsets;
//import java.time.Duration;
//import java.util.*;
//import java.util.concurrent.TimeUnit;
//@Service
//public class TrinoQueryServiceImpl implements TrinoQueryService {
//
//    @Value("${trino.host}")
//    private String host;
//
//    @Value("${trino.port:8080}")
//    private int port;
//
//    @Value("${trino.scheme:http}")
//    private String scheme;
//
//    @Value("${trino.user:admin}")
//    private String user;
//
//    @Value("${trino.source:database-api}")
//    private String source;
//
//    @Value("${trino.timeout-sec:60}")
//    private int timeoutSec;
//
//    @Value("${trino.max-rows:100000}")
//    private int maxRows;
//
//    @Value("${trino.basic-username:}")
//    private String basicUsername;
//
//    @Value("${trino.basic-password:}")
//    private String basicPassword;
//
//    private final ObjectMapper mapper = new ObjectMapper();
//
//    // Không đặt readTimeout cứng để tự quản lý deadline tổng
//    private final OkHttpClient http = new OkHttpClient.Builder()
//            .readTimeout(Duration.ofSeconds(0))
//            .build();
//
//    public Map<String, Object> execute(String catalog, String schema, String sql) throws Exception {
//        final long deadlineNs = System.nanoTime() + TimeUnit.SECONDS.toNanos(timeoutSec);
//
//        String postUrl = baseUrl() + "/v1/statement";
//        Request post = buildStatementPost(postUrl, catalog, schema, sql);
//
//        TrinoResp first = call(post);
//        if (first.error != null) throw new RuntimeException(errMsg(first));
//
//        String queryId = first.id;
//        List<Col> cols = toCols(first.columns);
//        List<Map<String, Object>> rows = new ArrayList<>();
//        long total = 0;
//        String updateType = first.updateType;
//        Long updateCount = first.updateCount;
//        Map<String, Object> stats = safeStats(first.stats);
//
//        if (first.data != null) {
//            addRows(rows, first.data, cols);
//            total += first.data.size();
//            if (total >= maxRows) first.nextUri = null;
//        }
//
//        String next = first.nextUri;
//        while (next != null) {
//            if (System.nanoTime() > deadlineNs) {
//                throw new RuntimeException("Timeout after " + timeoutSec + "s, queryId=" + queryId);
//            }
//            Request get = baseHeaders(new Request.Builder().url(next).get()).build();
//            TrinoResp resp = call(get);
//            if (resp.error != null) throw new RuntimeException(errMsg(resp));
//
//            if ((cols == null || cols.isEmpty()) && resp.columns != null) cols = toCols(resp.columns);
//            if (resp.data != null) {
//                addRows(rows, resp.data, cols);
//                total += resp.data.size();
//            }
//            if (resp.updateType != null) updateType = resp.updateType;
//            if (resp.updateCount != null) updateCount = resp.updateCount;
//            stats = merge(stats, resp.stats);
//
//            next = (total >= maxRows) ? null : resp.nextUri;
//            if (next != null) Thread.sleep(30);
//        }
//
//        Map<String, Object> payload = new LinkedHashMap<>();
//        payload.put("queryId", queryId);
//        payload.put("columns", cols);
//        payload.put("rowCount", rows.size());
//        payload.put("data", rows);
//        if (updateType != null) payload.put("updateType", updateType);
//        if (updateCount != null) payload.put("updateCount", updateCount);
//        payload.put("stats", stats);
//        return payload;
//    }
//
//    // ====== HTTP helpers ======
//
//    private Request buildStatementPost(String url, String catalog, String schema, String sql) {
//        RequestBody body = RequestBody.create(sql, MediaType.parse("text/plain; charset=utf-8"));
//        Request.Builder b = new Request.Builder().url(url).post(body);
//        baseHeaders(b);
//        if (catalog != null && !catalog.isBlank()) b.header("X-Trino-Catalog", catalog);
//        if (schema != null && !schema.isBlank())  b.header("X-Trino-Schema", schema);
//        return b.build();
//    }
//
//    private Request.Builder baseHeaders(Request.Builder b) {
//        b.header("X-Trino-User", user);
//        b.header("X-Trino-Source", source);
//        if (basicUsername != null && !basicUsername.isBlank()) {
//            String raw = basicUsername + ":" + (basicPassword != null ? basicPassword : "");
//            String token = Base64.getEncoder().encodeToString(raw.getBytes(StandardCharsets.UTF_8));
//            b.header("Authorization", "Basic " + token);
//        }
//        return b;
//    }
//
//    private TrinoResp call(Request req) throws Exception {
//        try (Response r = http.newCall(req).execute()) {
//            if (!r.isSuccessful()) {
//                String body = r.body() != null ? r.body().string() : "";
//                throw new RuntimeException("HTTP " + r.code() + ": " + body);
//            }
//            String json = r.body().string();
//            return mapper.readValue(json, TrinoResp.class);
//        }
//    }
//
//    private String baseUrl() {
//        return String.format("%s://%s:%d", scheme, host, port);
//    }
//
//    private static String errMsg(TrinoResp r) {
//        var e = r.error;
//        String m = (e != null && e.message != null) ? e.message : "Unknown Trino error";
//        return "Trino error (queryId=" + r.id + "): " + m;
//    }
//}
