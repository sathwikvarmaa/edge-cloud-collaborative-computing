package com.example.edgecloud.service;

import com.example.edgecloud.logic.*;
import com.example.edgecloud.model.ResultEntity;
import com.example.edgecloud.model.Task;
import com.example.edgecloud.repository.ResultRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;


@Service
public class SimulatorService {

    @Autowired
    private ResultRepository resultRepository;
    
    private static final int NUM_EDGE_SERVERS = 7;

    public Map<String, Object> runDGEM(int numTasks) {
        // Create multiple edge servers
        List<EdgeServer> edgeServers = new ArrayList<>();
        for (int i = 0; i < NUM_EDGE_SERVERS; i++) {
            edgeServers.add(new EdgeServer());
        }
        
        CloudServer cloud = new CloudServer();  
        DGEMAlgorithm dgem = new DGEMAlgorithm();
        Random rand = new Random();

        double totalDelay = 0.0;
        double totalEnergy = 0.0;
        List<Map<String, Object>> tasksResultList = new ArrayList<>();
        
        // Track edge server loads
        Map<Integer, Double> edgeLoads = new HashMap<>();
        for (int i = 0; i < NUM_EDGE_SERVERS; i++) {
            edgeLoads.put(i, 0.0);
        }
        double cloudLoad = 0.0;

        List<Task> tasks = IoTDevice.generateTasks(numTasks);

        for (Task t : tasks) {
            String decision;
            int edgeServerId = -1;
            double delay, energy;
            
            // Type1 (urgent) -> Always to nearest (least loaded) edge
            // Type2 (non-urgent) -> Always to cloud
            if ("Type1".equalsIgnoreCase(t.getType())) {
                // Type1: Go to nearest (least loaded) edge
                int nearestEdge = findLeastLoadedEdge(edgeLoads);
                decision = "edge-" + (nearestEdge + 1);
                edgeServerId = nearestEdge;
                EdgeServer edge = edgeServers.get(nearestEdge);
                delay = edge.process(t);
                energy = edge.getEnergyUsage();
                edgeLoads.put(nearestEdge, Math.min(1.0, edgeLoads.get(nearestEdge) + 0.05));
            } else {
                // Type2: Go to cloud
                decision = "cloud";
                delay = cloud.process(t);
                energy = cloud.getEnergyUsage();
                cloudLoad = Math.min(1.0, cloudLoad + 0.05);
            }

            ResultEntity entity = new ResultEntity(t.getId(), t.getType(), decision, delay, energy);
            resultRepository.save(entity);

            totalDelay += delay;
            totalEnergy += energy;

            Map<String, Object> r = new LinkedHashMap<>();
            r.put("taskId", t.getId());
            r.put("type", t.getType());
            r.put("location", decision);
            r.put("delay", delay);
            r.put("energy", energy);
            r.put("edgeServerId", edgeServerId);
            tasksResultList.add(r);
        }

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("avgDelay", numTasks == 0 ? 0 : totalDelay / numTasks);
        summary.put("avgEnergy", numTasks == 0 ? 0 : totalEnergy / numTasks);
        summary.put("tasks", tasksResultList);
        summary.put("edgeLoads", edgeLoads);
        summary.put("cloudLoad", cloudLoad);
        return summary;
    }
    
    private int findLeastLoadedEdge(Map<Integer, Double> edgeLoads) {
        int leastLoaded = 0;
        double minLoad = Double.MAX_VALUE;
        for (Map.Entry<Integer, Double> entry : edgeLoads.entrySet()) {
            if (entry.getValue() < minLoad) {
                minLoad = entry.getValue();
                leastLoaded = entry.getKey();
            }
        }
        return leastLoaded;
    }

    public List<ResultEntity> getAllResults() {
        return resultRepository.findAll();
    }
}
