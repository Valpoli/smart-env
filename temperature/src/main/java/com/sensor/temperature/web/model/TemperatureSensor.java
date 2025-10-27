package com.sensor.temperature.web.model;

import java.util.List;

public class TemperatureSensor {
    private int id;
    private List<Float> temperatureHisto;
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public List<Float> getTemperatureHisto() {
        return temperatureHisto;
    }
    public void setTemperatureHisto(List<Float> temperatureHisto) {
        this.temperatureHisto = temperatureHisto;
    }
    public TemperatureSensor(int id, List<Float> temperatureHisto) {
        this.id = id;
        this.temperatureHisto = temperatureHisto;
    }
    public TemperatureSensor() {
    }
    @Override
    public String toString() {
        return "Sensor [id=" + id + ", temperatureHisto=" + temperatureHisto + "]";
    }
}
