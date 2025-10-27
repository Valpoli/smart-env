package com.sensor.orchestrator.web.model;

import java.util.List;

public class LEDSensor {
    private int id;
    private List<Float> LEDHisto;
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public List<Float> getLEDHisto() {
        return LEDHisto;
    }
    public void setLEDHisto(List<Float> LEDHisto) {
        this.LEDHisto = LEDHisto;
    }
    public LEDSensor(int id, List<Float> LEDHisto) {
        this.id = id;
        this.LEDHisto = LEDHisto;
    }
    public LEDSensor() {
    }
    @Override
    public String toString() {
        return "Sensor [id=" + id + ", LEDHisto=" + LEDHisto + "]";
    }
}
