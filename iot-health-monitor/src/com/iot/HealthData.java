package com.iot;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class HealthData {
    private String timestamp;
    private int heartRate;
    private double temperature;
    private int spo2;

    public HealthData(int heartRate, double temperature, int spo2) {
        this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        this.heartRate = heartRate;
        this.temperature = temperature;
        this.spo2 = spo2;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public int getHeartRate() {
        return heartRate;
    }

    public double getTemperature() {
        return temperature;
    }

    public int getSpo2() {
        return spo2;
    }

    public String toJson() {
        return String.format(
                "{\"timestamp\": \"%s\", \"heartRate\": %d, \"temperature\": %.1f, \"spo2\": %d}",
                timestamp, heartRate, temperature, spo2).replace(',', '.');
    }

    public String toSafeJson() {
        return "{" +
                "\"timestamp\": \"" + timestamp + "\"," +
                "\"heartRate\": " + heartRate + "," +
                "\"temperature\": " + String.format(java.util.Locale.US, "%.1f", temperature) + "," +
                "\"spo2\": " + spo2 +
                "}";
    }
}
