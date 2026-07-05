package com.example.mqttdemo.simulator;

import com.example.mqttdemo.config.MqttConfig.MqttGateway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Locale;
import java.util.Random;

@Component
public class SensorSimulator {

    private static final Logger log = LoggerFactory.getLogger(SensorSimulator.class);

    private final MqttGateway mqttGateway;
    private final Random random = new Random();

    public SensorSimulator(MqttGateway mqttGateway) {
        this.mqttGateway = mqttGateway;
    }

    // Sensor 1 publishes every 5 seconds
    @Scheduled(fixedRate = 5000)
    public void simulateSensor1() {
        publishSensorData("sensor-temp-01", 20.0, 25.0, 55.0, 65.0);
    }

    // Sensor 2 publishes every 8 seconds
    @Scheduled(fixedRate = 8000)
    public void simulateSensor2() {
        publishSensorData("sensor-temp-02", 18.0, 22.0, 60.0, 70.0);
    }

    private void publishSensorData(String sensorId, double minTemp, double maxTemp, double minHum, double maxHum) {
        double temperature = minTemp + (maxTemp - minTemp) * random.nextDouble();
        double humidity = minHum + (maxHum - minHum) * random.nextDouble();

        // Round to 2 decimal places
        temperature = Math.round(temperature * 100.0) / 100.0;
        humidity = Math.round(humidity * 100.0) / 100.0;

        String timestamp = Instant.now().toString();

        // Generate JSON payload using Locale.US to ensure dots for decimals
        String json = String.format(Locale.US,
                "{\"sensorId\":\"%s\",\"timestamp\":\"%s\",\"temperature\":%.2f,\"humidity\":%.2f}",
                sensorId, timestamp, temperature, humidity);

        String topic = "sensors/" + sensorId;
        log.info("PUBLISHER simulating sensor: {} publishing to topic [{}] payload: {}", sensorId, topic, json);
        mqttGateway.sendToMqtt(json, topic);
    }
}
