package com.sensor.orchestrator.web.model;

import java.util.List;

public class LuminositySensor {
    private int id;
    private List<Float> luminosityHisto;
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public List<Float> getLuminosityHisto() {
        return luminosityHisto;
    }
    public void setLuminosityHisto(List<Float> luminosityHisto) {
        this.luminosityHisto = luminosityHisto;
    }
    public LuminositySensor(int id, List<Float> luminosityHisto) {
        this.id = id;
        this.luminosityHisto = luminosityHisto;
    }
    public LuminositySensor() {
    }
    @Override
    public String toString() {
        return "Sensor [id=" + id + ", luminosityHisto=" + luminosityHisto + "]";
    }
}
