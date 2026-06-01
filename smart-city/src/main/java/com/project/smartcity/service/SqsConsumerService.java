package com.project.smartcity.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.smartcity.model.TrafficData;
import io.awspring.cloud.sqs.annotation.SqsListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class SqsConsumerService {

    private static final Logger log = LoggerFactory.getLogger(SqsConsumerService.class);
    
    private final TrafficDataService trafficDataService;
    private final ObjectMapper objectMapper;

    public SqsConsumerService(TrafficDataService trafficDataService, ObjectMapper objectMapper) {
        this.trafficDataService = trafficDataService;
        this.objectMapper = objectMapper;
    }

    @SqsListener("${app.aws.sqs.queue-name}")
    public void receiveMessage(String message) {
        log.info("SQS'ten mesaj alindi: {}", message);
        try {
            JsonNode jsonNode = objectMapper.readTree(message);
            
            TrafficData data = new TrafficData();
            data.setRegion(jsonNode.get("region").asText());
            data.setVehicleCount(jsonNode.get("vehicle_count").asInt());
            data.setAverageSpeed(jsonNode.get("average_speed").asInt());
            
            String timestampStr = jsonNode.get("timestamp").asText();
            data.setTimestamp(LocalDateTime.parse(timestampStr, DateTimeFormatter.ISO_DATE_TIME));
            
            trafficDataService.saveAndBroadcast(data);
            log.info("Veri basariyla islendi ve veritabanina kaydedildi.");
        } catch (Exception e) {
            log.error("SQS mesaji islenirken hata olustu: {}", e.getMessage());
        }
    }
}
