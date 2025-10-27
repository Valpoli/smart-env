package com.sensor.humidity.web.controller;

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

import com.sensor.humidity.web.model.HumiditySensor;

@RestController
@RequestMapping("/Humidity")
public class HumidityController {
    List<HumiditySensor> humiditySensors = new ArrayList<>();
    @GetMapping("/all")
    public ResponseEntity<List<HumiditySensor>> diplayAll()
    {
        return new ResponseEntity<List<HumiditySensor>>(humiditySensors, HttpStatus.OK);
    }
    @GetMapping("/{id}")
    public ResponseEntity<?> findSensor(@PathVariable int id)
    {
        HumiditySensor res = null;
        for (HumiditySensor hs : humiditySensors){
            if (hs.getId() == id)
            {
                res = hs;
            }
        }
        if (res == null)
        {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("ressource not found");
        }
        return new ResponseEntity<HumiditySensor>(res, HttpStatus.OK);
    }
    @GetMapping("/{id}/la")
    public ResponseEntity<?> findLa(@PathVariable int id)
    {
        Float res = null;
        for (HumiditySensor hs : humiditySensors){
            if (hs.getId() == id)
            {
                int lastIndex = hs.getHumidityHisto().size() - 1;
                res = hs.getHumidityHisto().get(lastIndex);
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
        for (HumiditySensor hs : humiditySensors){
            if (hs.getId() == id)
            {
                res = hs.getHumidityHisto().get(0);
            }
        }
        if (res == null)
        {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("ressource not found");
        }
        return new ResponseEntity<Float>(res, HttpStatus.OK);
    }
    @PostMapping("/addSensor")
    public ResponseEntity<?> addSensor(@RequestBody HumiditySensor humiditySensor)
    {
        for (HumiditySensor hs : humiditySensors){
            if (hs.getId() == humiditySensor.getId())
            {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("ressource already exists");
            }
        }
        humiditySensors.add(humiditySensor);
        return new ResponseEntity<HumiditySensor>(humiditySensor, HttpStatus.CREATED);
    }
    @PostMapping("/addValue/{id}")
    public ResponseEntity<?> addValue(@PathVariable int id, @RequestBody Float newValue)
    {
        Float res = null;
        for (HumiditySensor hs : humiditySensors){
            if (hs.getId() == id)
            {                                                                                   
                res = newValue;
                List<Float> humidityHisto = hs.getHumidityHisto();
                humidityHisto.add(newValue);
                hs.setHumidityHisto(humidityHisto);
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