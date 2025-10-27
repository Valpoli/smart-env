package com.sensor.luminosity.web.controller;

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

import com.sensor.luminosity.web.model.LuminositySensor;

@RestController
@RequestMapping("/Luminosity")
public class LuminosityController {
    List<LuminositySensor> luminositySensors = new ArrayList<>();
    @GetMapping("/all")
    public ResponseEntity<List<LuminositySensor>> diplayAll()
    {
        return new ResponseEntity<List<LuminositySensor>>(luminositySensors, HttpStatus.OK);
    }
    @GetMapping("/{id}")
    public ResponseEntity<?> findSensor(@PathVariable int id)
    {
        LuminositySensor res = null;
        for (LuminositySensor hs : luminositySensors){
            if (hs.getId() == id)
            {
                res = hs;
            }
        }
        if (res == null)
        {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("ressource not found");
        }
        return new ResponseEntity<LuminositySensor>(res, HttpStatus.OK);
    }
    @GetMapping("/{id}/la")
    public ResponseEntity<?> findLa(@PathVariable int id)
    {
        Float res = null;
        for (LuminositySensor hs : luminositySensors){
            if (hs.getId() == id)
            {
                int lastIndex = hs.getLuminosityHisto().size() - 1;
                res = hs.getLuminosityHisto().get(lastIndex);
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
        for (LuminositySensor hs : luminositySensors){
            if (hs.getId() == id)
            {
                res = hs.getLuminosityHisto().get(0);
            }
        }
        if (res == null)
        {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("ressource not found");
        }
        return new ResponseEntity<Float>(res, HttpStatus.OK);
    }
    @PostMapping("/addSensor")
    public ResponseEntity<?> addSensor(@RequestBody LuminositySensor luminositySensor)
    {
        for (LuminositySensor hs : luminositySensors){
            if (hs.getId() == luminositySensor.getId())
            {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("ressource already exists");
            }
        }
        luminositySensors.add(luminositySensor);
        return new ResponseEntity<LuminositySensor>(luminositySensor, HttpStatus.CREATED);
    }
    @PostMapping("/addValue/{id}")
    public ResponseEntity<?> addValue(@PathVariable int id, @RequestBody Float newValue)
    {
        Float res = null;
        for (LuminositySensor hs : luminositySensors){
            if (hs.getId() == id)
            {                                                                                   
                res = newValue;
                List<Float> luminosityHisto = hs.getLuminosityHisto();
                luminosityHisto.add(newValue);
                hs.setLuminosityHisto(luminosityHisto);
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