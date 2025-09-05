package bkav.com.springboot.services.impl;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.sql.*;
import java.util.Properties;
import java.util.function.Function;

@Component
public class TrinoClient {
    @Value("${trino.host}") private String host;
    @Value("${trino.port}") private int port;
    @Value("${trino.user}") private String user;
    @Value("${trino.source:database-api}") private String source;

    private Connection newConnection() throws SQLException {
        String url = "jdbc:trino://" + host + ":" + port;
        Properties props = new Properties();
        props.setProperty("user", user);
        props.setProperty("source", source);
        return DriverManager.getConnection(url, props);
    }

    public <T> T query(String sql, Function<ResultSet, T> mapper) throws SQLException {
        try (Connection c = newConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return mapper.apply(rs);
        }
    }
}
