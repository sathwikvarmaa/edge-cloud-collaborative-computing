package com.example.edgecloud.logic;

import com.example.edgecloud.model.Task;


public class EdgeServer {

    private double processingSpeed;

    
    private double energyPerTask;

   
    public EdgeServer() {
        this.processingSpeed = 3.0; 
        this.energyPerTask = 5.5;  
    }

 
    public EdgeServer(double processingSpeed, double energyPerTask) {
        this.processingSpeed = processingSpeed;
        this.energyPerTask = energyPerTask;
    }

 
    public double process(Task t) {
        return t.getSize() / processingSpeed;
    }

 
    public double getEnergyUsage() {
        return energyPerTask;
    }
}
