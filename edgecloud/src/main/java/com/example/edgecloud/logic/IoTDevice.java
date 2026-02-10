package com.example.edgecloud.logic;

import com.example.edgecloud.model.Task;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;


public class IoTDevice {

    public static List<Task> generateTasks(int count) {
        List<Task> tasks = new ArrayList<>(count);
        Random rand = new Random();
        
        // Balanced generation: 50% Type1, 50% Type2
        int type1Count = count / 2;
        int type2Count = count - type1Count; // Handles odd counts
        
        // Create Type1 tasks
        for (int i = 1; i <= type1Count; i++) {
            double size = 50 + rand.nextDouble() * 150;
            double deadline = 200; // Urgent deadline
            tasks.add(new Task(i, "Type1", size, deadline));
        }
        
        // Create Type2 tasks
        for (int i = 1; i <= type2Count; i++) {
            double size = 50 + rand.nextDouble() * 150;
            double deadline = 800; // Non-urgent deadline
            tasks.add(new Task(type1Count + i, "Type2", size, deadline));
        }
        
        // Shuffle to mix Type1 and Type2 tasks
        java.util.Collections.shuffle(tasks);
        
        return tasks;
    }
}