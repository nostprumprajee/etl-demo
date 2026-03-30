package com.demo.etl;

import com.demo.etl.pipeline.Pipeline;
import com.demo.etl.api.MetricsServer;

public class Main {
    public static void main(String[] args) throws Exception {
        String filePath = "data.txt"; // ใส่ไฟล์ใหญ่ๆ ได้เลย

        Pipeline pipeline = new Pipeline();
        pipeline.start(filePath);

        MetricsServer.start(pipeline.getMetrics());
    }
}