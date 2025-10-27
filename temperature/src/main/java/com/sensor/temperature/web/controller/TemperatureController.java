package com.sensor.temperature.web.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sensor.temperature.web.model.TemperatureSensor;

@RestController
@RequestMapping("/Temperature")
public class TemperatureController {
    List<TemperatureSensor> temperatureSensors = new ArrayList<>();
    @GetMapping("/all")
    public ResponseEntity<List<TemperatureSensor>> diplayAll()
    {
        return new ResponseEntity<List<TemperatureSensor>>(temperatureSensors, HttpStatus.OK);
    }
    @GetMapping("/{id}")
    public ResponseEntity<?> findSensor(@PathVariable int id)
    {
        TemperatureSensor res = null;
        for (TemperatureSensor hs : temperatureSensors){
            if (hs.getId() == id)
            {
                res = hs;
            }
        }
        if (res == null)
        {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("ressource not found");
        }
        return new ResponseEntity<TemperatureSensor>(res, HttpStatus.OK);
    }
    @GetMapping("/{id}/la")
    public ResponseEntity<?> findLa(@PathVariable int id)
    {
        Float res = null;
        for (TemperatureSensor hs : temperatureSensors){
            if (hs.getId() == id)
            {
                int lastIndex = hs.getTemperatureHisto().size() - 1;
                res = hs.getTemperatureHisto().get(lastIndex);
            }
        }
        if (res == null)
        {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("ressource not found");
        }
        return new ResponseEntity<Float>(res, HttpStatus.OK);
    }
    @GetMapping("/{id}/ol")
    public ResponseEntity<?> findOl(@PathVariable int id)
    {
        Float res = null;
        for (TemperatureSensor hs : temperatureSensors){
            if (hs.getId() == id)
            {
                res = hs.getTemperatureHisto().get(0);
            }
        }
        if (res == null)
        {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("ressource not found");
        }
        return new ResponseEntity<Float>(res, HttpStatus.OK);
    }
    @PostMapping("/addSensor")
    public ResponseEntity<?> addSensor(@RequestBody TemperatureSensor temperatureSensor)
    {
        for (TemperatureSensor hs : temperatureSensors){
            if (hs.getId() == temperatureSensor.getId())
            {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("ressource already exists");
            }
        }
        temperatureSensors.add(temperatureSensor);
        return new ResponseEntity<TemperatureSensor>(temperatureSensor, HttpStatus.CREATED);
    }
    @PostMapping("/addValue/{id}")
    public ResponseEntity<?> addValue(@PathVariable int id, @RequestBody Float newValue)
    {
        Float res = null;
        for (TemperatureSensor hs : temperatureSensors){
            if (hs.getId() == id)
            {                                                                                   
                res = newValue;
                List<Float> temperatureHisto = hs.getTemperatureHisto();
                temperatureHisto.add(newValue);
                hs.setTemperatureHisto(temperatureHisto);
                break;
            }
        }
        if (res == null)
        {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("ressource not found");
        }
        return new ResponseEntity<Float>(newValue, HttpStatus.CREATED);
    }
}