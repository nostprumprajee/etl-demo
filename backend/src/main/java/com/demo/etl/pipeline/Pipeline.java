package com.demo.etl.pipeline;

import java.io.*;
import java.util.concurrent.*;

public class Pipeline {

    private final Metrics metrics = new Metrics();
    private final BlockingQueue<String> queue = new ArrayBlockingQueue<>(10000);

    public Metrics getMetrics() {
        return metrics;
    }

    public void start(String filePath) {
        ExecutorService executor = Executors.newFixedThreadPool(3);

        // Reader
        executor.submit(() -> {
            try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
                String line;
                while ((line = br.readLine()) != null) {
                    queue.put(line);
                    metrics.queueSize.set(queue.size());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        // Worker
        executor.submit(() -> {
            while (true) {
                try {
                    String line = queue.take();

                    // simulate transform
                    if (line.contains("BAD")) {
                        metrics.errors.incrementAndGet();
                        continue;
                    }

                    // fake processing delay
                    Thread.sleep(1);

                    metrics.rowsProcessed.incrementAndGet();
                    metrics.queueSize.set(queue.size());

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }
}