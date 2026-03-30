package com.demo.etl.api;

import com.demo.etl.pipeline.Metrics;
import com.demo.etl.pipeline.Pipeline;
import com.sun.net.httpserver.HttpServer;

import java.io.OutputStream;
import java.net.InetSocketAddress;

public class MetricsServer {

    public static void start(Pipeline pipeline) throws Exception {
        Metrics metrics = pipeline.getMetrics();

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // metrics API
        server.createContext("/metrics", exchange -> {
            String response = String.format(
                    "{\"throughput\": %d, \"rows\": %d, \"errors\": %d, \"queue\": %d, \"memory\": %d}",
                    metrics.getThroughput(),
                    metrics.rowsProcessed.get(),
                    metrics.errors.get(),
                    metrics.queueSize.get(),
                    metrics.getUsedMemoryMB()
            );

            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.sendResponseHeaders(200, response.getBytes().length);

            OutputStream os = exchange.getResponseBody();
            os.write(response.getBytes());
            os.close();
        });

        // control API
        server.createContext("/control/slow", exchange -> {
            String query = exchange.getRequestURI().getQuery();

            boolean enable = query != null && query.contains("enable=true");

            pipeline.setSlowMode(enable); // ✅ ตอนนี้ใช้ได้แล้ว

            String response = "slowMode=" + enable;

            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.sendResponseHeaders(200, response.length());

            OutputStream os = exchange.getResponseBody();
            os.write(response.getBytes());
            os.close();
        });

        server.start();
        System.out.println("Server running at http://localhost:8080");
    }
}