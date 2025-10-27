package com.sensor.orchestrator.web.model;

import java.util.List;

public class HumiditySensor {
    private int id;
    private List<Float> humidityHisto;
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public List<Float> getHumidityHisto() {
        return humidityHisto;
    }
    public void setHumidityHisto(List<Float> humidityHisto) {
        this.humidityHisto = humidityHisto;
    }
    public HumiditySensor(int id, List<Float> humidityHisto) {
        this.id = id;
        this.humidityHisto = humidityHisto;
    }
    public HumiditySensor() {
    }
    @Override
    public String toString() {
        return "Sensor [id=" + id + ", humidityHisto=" + humidityHisto + "]";
    }
}
