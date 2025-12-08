package com.gm.notionsqletl.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gm.notionsqletl.etl.DefaultEtlPipeline;

@RestController
@RequestMapping("/api/etl")
public class EtlController {

    private static final Logger log = LoggerFactory.getLogger(EtlController.class);

    private final DefaultEtlPipeline pipeline;

    public EtlController(DefaultEtlPipeline pipeline) {
        this.pipeline = pipeline;
    }

    @PostMapping("/run")
    public ResponseEntity<String> runEtl() {
        log.info("Manual ETL trigger called.");
        int processed = pipeline.run();
        return ResponseEntity.ok("ETL run completed. Processed " + processed + " records.");
    }
}
