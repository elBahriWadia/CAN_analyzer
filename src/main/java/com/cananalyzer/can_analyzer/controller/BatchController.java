package com.cananalyzer.can_analyzer.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.*;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.repository.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.repository.JobRestartException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/batch")
@Slf4j
public class BatchController {

    @Autowired
    private JobLauncher jobLauncher;

    @Autowired
    private Job spectatorAnalysisJob;

    /**
     * Start the batch job
     *
     * Example: POST http://localhost:8080/api/batch/start
     * Body: {
     *   "jsonFile": "data/spectators.json",
     *   "xmlFile": "data/spectators.xml"
     * }
     */
    @PostMapping("/start")
    public ResponseEntity<Map<String, Object>> startBatchJob(
            @RequestBody Map<String, String> request) {

        Map<String, Object> response = new HashMap<>();

        try {
            String jsonFile = request.get("jsonFile");
            String xmlFile = request.get("xmlFile");

            if (jsonFile == null || xmlFile == null) {
                response.put("status", "error");
                response.put("message", "Both jsonFile and xmlFile are required");
                return ResponseEntity.badRequest().body(response);
            }

            // Create job parameters
            JobParameters jobParameters = new JobParametersBuilder()
                    .addString("inputJsonFile", jsonFile)
                    .addString("inputXmlFile", xmlFile)
                    .addLong("startTime", System.currentTimeMillis())
                    .toJobParameters();

            // Launch job
            JobExecution jobExecution = jobLauncher.run(spectatorAnalysisJob, jobParameters);

            response.put("status", "started");
            response.put("jobId", jobExecution.getId());
            response.put("jobStatus", jobExecution.getStatus().toString());
            response.put("message", "Batch job started successfully");

            log.info("Batch job started with ID: {}", jobExecution.getId());

            return ResponseEntity.ok(response);

        } catch (JobExecutionAlreadyRunningException e) {
            response.put("status", "error");
            response.put("message", "Job is already running");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);

        } catch (JobRestartException e) {
            response.put("status", "error");
            response.put("message", "Job restart failed");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);

        } catch (JobInstanceAlreadyCompleteException e) {
            response.put("status", "error");
            response.put("message", "Job instance already completed");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);

        } catch (Exception e) {
            log.error("Error starting batch job", e);
            response.put("status", "error");
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "CAN 2025 Spectator Analysis");
        return ResponseEntity.ok(response);
    }
}
