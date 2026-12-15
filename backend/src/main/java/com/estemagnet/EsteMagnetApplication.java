package com.estemagnet;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

@SpringBootApplication
public class EsteMagnetApplication {

    public static void main(String[] args) {
        configureDatasourceFromDatabaseUrl();
        SpringApplication.run(EsteMagnetApplication.class, args);
    }

    /**
     * Converts Vercel/Neon style DATABASE_URL or POSTGRES_URL
     * (postgresql://user:pass@host:5432/db?sslmode=require)
     * into Spring Boot JDBC properties when SPRING_DATASOURCE_URL is not set.
     */
    private static void configureDatasourceFromDatabaseUrl() {
        if (System.getenv("SPRING_DATASOURCE_URL") != null && !System.getenv("SPRING_DATASOURCE_URL").isBlank()) {
            return;
        }
        String rawUrl = firstNonBlank(
                System.getenv("DATABASE_URL"),
                System.getenv("POSTGRES_URL"),
                System.getenv("DATABASE_URL_UNPOOLED")
        );
        if (rawUrl == null || rawUrl.startsWith("jdbc:")) {
            return;
        }
        try {
            String normalized = rawUrl.replaceFirst("^postgres://", "postgresql://");
            URI uri = URI.create(normalized);
            String host = uri.getHost();
            int port = uri.getPort();
            String path = uri.getPath();
            String query = uri.getRawQuery();

            StringBuilder jdbc = new StringBuilder("jdbc:postgresql://").append(host);
            if (port > 0) {
                jdbc.append(":").append(port);
            }
            jdbc.append(path);
            if (query != null && !query.isBlank()) {
                jdbc.append("?").append(query);
            }
            System.setProperty("spring.datasource.url", jdbc.toString());

            String userInfo = uri.getRawUserInfo();
            if (userInfo != null && !userInfo.isBlank()) {
                String[] parts = userInfo.split(":", 2);
                System.setProperty("spring.datasource.username", URLDecoder.decode(parts[0], StandardCharsets.UTF_8));
                if (parts.length > 1) {
                    System.setProperty("spring.datasource.password", URLDecoder.decode(parts[1], StandardCharsets.UTF_8));
                }
            }
        } catch (Exception ignored) {
            // Fall back to default application.yml settings
        }
    }

    private static String firstNonBlank(String... values) {
        for (String v : values) {
            if (v != null && !v.isBlank()) return v;
        }
        return null;
    }
}
