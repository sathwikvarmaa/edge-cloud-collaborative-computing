package com.example.edgecloud.model;


public class Task {
    private int id;
    private String type;
    private double size; 
    private double deadline; 

    public Task() {}

    public Task(int id, String type, double size, double deadline) {
        this.id = id;
        this.type = type;
        this.size = size;
        this.deadline = deadline;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public double getSize() { return size; }
    public void setSize(double size) { this.size = size; }
    public double getDeadline() { return deadline; }
    public void setDeadline(double deadline) { this.deadline = deadline; }
}
