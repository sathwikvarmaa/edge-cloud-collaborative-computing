package com.example.edgecloud.model;

import jakarta.persistence.*;

@Entity
@Table(name = "results")
public class ResultEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int taskId;
    private String taskType;
    private String location;
    private double delay;
    private double energy;

    public ResultEntity() {}

    public ResultEntity(int taskId, String taskType, String location, double delay, double energy) {
        this.taskId = taskId;
        this.taskType = taskType;
        this.location = location;
        this.delay = delay;
        this.energy = energy;
    }

    public Long getId() { return id; }
    public int getTaskId() { return taskId; }
    public void setTaskId(int taskId) { this.taskId = taskId; }
    public String getTaskType() { return taskType; }
    public void setTaskType(String taskType) { this.taskType = taskType; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public double getDelay() { return delay; }
    public void setDelay(double delay) { this.delay = delay; }
    public double getEnergy() { return energy; }
    public void setEnergy(double energy) { this.energy = energy; }
}
