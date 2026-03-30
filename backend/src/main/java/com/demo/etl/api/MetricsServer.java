package com.demo.etl.api;

import com.demo.etl.pipeline.Metrics;
import com.sun.net.httpserver.HttpServer;

import java.io.OutputStream;
import java.net.InetSocketAddress;

public class MetricsServer {

    public static void start(Metrics metrics) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/metrics", exchange -> {
            String response = String.format(
                    "{\"throughput\": %d, \"rows\": %d, \"errors\": %d, \"queue\": %d}",
                    metrics.getThroughput(),
                    metrics.rowsProcessed.get(),
                    metrics.errors.get(),
                    metrics.queueSize.get()
            );

            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");

            exchange.sendResponseHeaders(200, response.getBytes().length);
            OutputStream os = exchange.getResponseBody();
            os.write(response.getBytes());
            os.close();
        });

        server.start();
        System.out.println("Metrics server running on http://localhost:8080/metrics");
    }
}