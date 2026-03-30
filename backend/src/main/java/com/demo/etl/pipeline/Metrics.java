package com.demo.etl.pipeline;

import java.util.concurrent.atomic.AtomicLong;

public class Metrics {
    public AtomicLong rowsProcessed = new AtomicLong(0);
    public AtomicLong errors = new AtomicLong(0);
    public AtomicLong queueSize = new AtomicLong(0);

    public volatile long startTime = System.currentTimeMillis();

    public long getThroughput() {
        long elapsed = (System.currentTimeMillis() - startTime) / 1000;
        return elapsed == 0 ? 0 : rowsProcessed.get() / elapsed;
    }
    public long getUsedMemoryMB() {
        Runtime rt = Runtime.getRuntime();
        return (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024);
    }
}