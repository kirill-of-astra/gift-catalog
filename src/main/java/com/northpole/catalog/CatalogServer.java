package com.northpole.catalog;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/** Read-only catalog of Christmas gifts. Prices are in euro cents. */
public final class CatalogServer {

    record Gift(String id, String name, int priceCents) {
        String toJson() {
            return String.format("{\"id\":\"%s\",\"name\":\"%s\",\"priceCents\":%d}", id, name, priceCents);
        }
    }

    // Values are plain ASCII without quotes, so they need no JSON escaping.
    private static final List<Gift> GIFTS = List.of(
            new Gift("train", "Wooden train set", 3500),
            new Gift("teddy", "Teddy bear", 2000),
            new Gift("globe", "Snow globe", 1500),
            new Gift("sled", "Classic sled", 6000));

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8081"));

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", CatalogServer::handle);
        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();
        System.out.println("gift-catalog listening on port " + port);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> server.stop(1)));
    }

    private static void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();

        if (!exchange.getRequestMethod().equals("GET")) {
            send(exchange, 405, "{\"error\":\"method not allowed\"}");
        } else if (path.equals("/health")) {
            send(exchange, 200, "{\"status\":\"ok\"}");
        } else if (path.equals("/gifts")) {
            send(exchange, 200, GIFTS.stream().map(Gift::toJson).collect(Collectors.joining(",", "[", "]")));
        } else if (path.startsWith("/gifts/")) {
            String id = path.substring("/gifts/".length());
            Gift gift = GIFTS.stream().filter(g -> g.id().equals(id)).findFirst().orElse(null);
            if (gift == null) {
                send(exchange, 404, "{\"error\":\"gift not found\"}");
            } else {
                send(exchange, 200, gift.toJson());
            }
        } else {
            send(exchange, 404, "{\"error\":\"not found\"}");
        }
    }

    private static void send(HttpExchange exchange, int status, String json) throws IOException {
        byte[] body = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, body.length);
        try (var out = exchange.getResponseBody()) {
            out.write(body);
        }
    }
}
