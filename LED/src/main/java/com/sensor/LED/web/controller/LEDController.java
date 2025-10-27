package com.sensor.LED.web.controller;

import java.net.HttpURLConnection;
import java.net.URL;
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

import com.sensor.LED.web.model.LEDSensor;

@RestController
@RequestMapping("/LED")
public class LEDController {
    List<LEDSensor> LEDSensors = new ArrayList<>();
    @GetMapping("/all")
    public ResponseEntity<List<LEDSensor>> diplayAll()
    {
        return new ResponseEntity<List<LEDSensor>>(LEDSensors, HttpStatus.OK);
    }
    @GetMapping("/{id}")
    public ResponseEntity<?> findSensor(@PathVariable int id)
    {
        LEDSensor res = null;
        for (LEDSensor hs : LEDSensors){
            if (hs.getId() == id)
            {
                res = hs;
            }
        }
        if (res == null)
        {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("ressource not found");
        }
        return new ResponseEntity<LEDSensor>(res, HttpStatus.OK);
    }
    @GetMapping("/{id}/la")
    public ResponseEntity<?> findLa(@PathVariable int id)
    {
        Float res = null;
        for (LEDSensor hs : LEDSensors){
            if (hs.getId() == id)
            {
                int lastIndex = hs.getLEDHisto().size() - 1;
                res = hs.getLEDHisto().get(lastIndex);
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
        for (LEDSensor hs : LEDSensors){
            if (hs.getId() == id)
            {
                res = hs.getLEDHisto().get(0);
            }
        }
        if (res == null)
        {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("ressource not found");
        }
        return new ResponseEntity<Float>(res, HttpStatus.OK);
    }
    @PostMapping("/addSensor")
    public ResponseEntity<?> addSensor(@RequestBody LEDSensor LEDSensor)
    {
        for (LEDSensor hs : LEDSensors){
            if (hs.getId() == LEDSensor.getId())
            {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("ressource already exists");
            }
        }
        LEDSensors.add(LEDSensor);
        return new ResponseEntity<LEDSensor>(LEDSensor, HttpStatus.CREATED);
    }
    @PostMapping("/addValue/{id}")
    public ResponseEntity<?> addValue(@PathVariable int id, @RequestBody Float newValue)
    {
        Float res = null;
        for (LEDSensor hs : LEDSensors){
            if (hs.getId() == id)
            {                                                                                   
                res = newValue;
                List<Float> LEDHisto = hs.getLEDHisto();
                LEDHisto.add(newValue);
                hs.setLEDHisto(LEDHisto);
                break;
            }
        }
        if (res == null)
        {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("ressource not found");
        }
        return new ResponseEntity<Float>(newValue, HttpStatus.CREATED);
    }

    @GetMapping("/changeLed/{id}")
    public ResponseEntity<?> ledon(@PathVariable int id)
    {
        try{
        String call = "on";
        if (id != 1)
        {
            call = "off";
        }
        URL url = new URL("http://172.20.10.7/led" + call);
        // Open a connection to the specified URL
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        // Set the request method to GET
        connection.setRequestMethod("GET");

        // Get the response code
        int responseCode = connection.getResponseCode();
        // System.out.println("Response Code: " + responseCode);
        }
        catch(Exception e) {
            e.printStackTrace();
        }
        return new ResponseEntity<Integer>(id, HttpStatus.OK);
    }
}