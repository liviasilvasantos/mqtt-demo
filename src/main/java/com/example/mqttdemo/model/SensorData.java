package com.example.mqttdemo.model;

public record SensorData(
    String sensorId,
    String timestamp,
    double temperature,
    double humidity
) {}
