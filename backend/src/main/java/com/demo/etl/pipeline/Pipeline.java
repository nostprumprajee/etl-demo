package com.demo.etl.pipeline;

import java.io.*;
import java.util.concurrent.*;

public class Pipeline {

    private final Metrics metrics = new Metrics();
    private final BlockingQueue<String> queue = new ArrayBlockingQueue<>(10000);
    private volatile boolean slowMode = false;
    private final int WORKER_COUNT = Runtime.getRuntime().availableProcessors();

    public Metrics getMetrics() {
        return metrics;
    }
    public void setSlowMode(boolean slow) {
        this.slowMode = slow;
    }

    public void start(String filePath) {
        ExecutorService executor = Executors.newFixedThreadPool(WORKER_COUNT + 1);

        // Reader (เหมือนเดิม)
        executor.submit(() -> {
            try (BufferedReader br = new BufferedReader(new FileReader(filePath), 1024 * 1024)) { // 👈 buffer 1MB
                String line;
                while ((line = br.readLine()) != null) {
                    queue.put(line);
                    metrics.queueSize.set(queue.size());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        // 👇 Multiple workers
        for (int i = 0; i < WORKER_COUNT; i++) {
            executor.submit(() -> {
                while (true) {
                    try {
                        String line = queue.take();

                        if (line.contains("BAD")) {
                            metrics.errors.incrementAndGet();
                            continue;
                        }

                        metrics.rowsProcessed.incrementAndGet();

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });
        }
    }
}