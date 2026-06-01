package com.project.smartcity.service;

import com.project.smartcity.model.TrafficData;
import com.project.smartcity.repository.TrafficDataRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TrafficDataService {

    private final TrafficDataRepository repository;
    private final SimpMessagingTemplate messagingTemplate;

    public TrafficDataService(TrafficDataRepository repository, SimpMessagingTemplate messagingTemplate) {
        this.repository = repository;
        this.messagingTemplate = messagingTemplate;
    }

    public TrafficData saveAndBroadcast(TrafficData data) {
        TrafficData savedData = repository.save(data);
        messagingTemplate.convertAndSend("/topic/traffic", savedData);
        return savedData;
    }

    public List<TrafficData> getRecentTrafficData() {
        return repository.findTop50ByOrderByTimestampDesc();
    }
}
