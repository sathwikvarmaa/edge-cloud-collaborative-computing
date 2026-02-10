package com.example.edgecloud.logic;

import com.example.edgecloud.model.Task;


public class CloudServer {

   
    private double processingSpeed;

 
    private double transmissionDelay;

    
    private double energyPerTask;

    public CloudServer() {
        this.processingSpeed = 12.0;     
        this.transmissionDelay = 120.0;  
        this.energyPerTask = 1.5;        
    }

    public CloudServer(double processingSpeed, double transmissionDelay, double energyPerTask) {
        this.processingSpeed = processingSpeed;
        this.transmissionDelay = transmissionDelay;
        this.energyPerTask = energyPerTask;
    }

   
    public double process(Task t) {
        double computationDelay = t.getSize() / processingSpeed;
        return transmissionDelay + computationDelay;
    }

    public double getEnergyUsage() {
        return energyPerTask;
    }

    public double getTransmissionDelay() {
        return transmissionDelay;
    }
}
