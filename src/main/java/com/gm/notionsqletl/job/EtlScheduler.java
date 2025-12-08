package com.gm.notionsqletl.job;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.gm.notionsqletl.etl.DefaultEtlPipeline;

@Component
public class EtlScheduler {

    private static final Logger log = LoggerFactory.getLogger(EtlScheduler.class);

    private final DefaultEtlPipeline pipeline;

    public EtlScheduler(DefaultEtlPipeline pipeline) {
        this.pipeline = pipeline;
    }

    @Scheduled(cron = "${etl.cron}")
    public void scheduledRun() {
        log.info("Starting scheduled Notion → SQL ETL run...");
        int processed = pipeline.run();
        log.info("ETL finished. Processed {} records.", processed);
    }
}
