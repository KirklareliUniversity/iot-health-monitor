package com.iot;

import java.util.Random;

public class SimulatorService implements Runnable {
    private volatile HealthData currentData;
    private final Random random = new Random();
    private boolean running = true;

    public SimulatorService() {

        updateData();
    }

    @Override
    public void run() {
        System.out.println("Simulator Service started...");
        while (running) {
            try {
                updateData();
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("Simulator interrupted");
            }
        }
    }

    private void updateData() {

        int heartRate = 60 + random.nextInt(60);
        double temperature = 36.0 + (random.nextDouble() * 1.5);
        int spo2 = 90 + random.nextInt(10);

        this.currentData = new HealthData(heartRate, temperature, spo2);

    }

    public HealthData getCurrentData() {
        return currentData;
    }

    public void stop() {
        this.running = false;
    }
}
