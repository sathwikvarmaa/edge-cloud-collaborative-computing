package com.example.edgecloud.logic;

import com.example.edgecloud.model.Task;


public class DGEMAlgorithm {
	private double type1EdgeThreshold;
    private double type2CloudThreshold;
    public DGEMAlgorithm() {
        this.type1EdgeThreshold = 0.80;
        this.type2CloudThreshold = 0.90;
    }
    public DGEMAlgorithm(double type1EdgeThreshold, double type2CloudThreshold) {
        this.type1EdgeThreshold = type1EdgeThreshold;
        this.type2CloudThreshold = type2CloudThreshold;
    }
    public String decide(Task t, double edgeLoad, double cloudLoad) {
        if ("Type1".equalsIgnoreCase(t.getType())) {
            return edgeLoad < type1EdgeThreshold ? "edge" : "cloud";
        } else {
            return cloudLoad < type2CloudThreshold ? "cloud" : "edge";
        }
    }
}
