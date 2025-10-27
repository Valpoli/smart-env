package com.sensor.orchestrator.web.controller;
import java.net.HttpURLConnection;
import java.net.URL;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

@RestController
public class OrchestratorController {
    @Autowired
    private RestTemplate restTemplate;
    private String luminosityUrl = "http://localhost:9092/Luminosity/";
    private String LEDUrl = "http://localhost:9091/LED/";
    private String humidityUrl = "http://localhost:9093/Humidity/";
    private String temperatureUrl = "http://localhost:9095/Temperature/";
    private String ip = "172.20.10.7";


    @GetMapping("/manageLed/{id}")
    public ResponseEntity<?> manageLed(@PathVariable int id)
    {
        String res = "off";
        ResponseEntity<Float> lum = restTemplate.getForEntity(luminosityUrl + String.valueOf(id) + "/la",Float.class);
        if (lum.getStatusCode() != HttpStatus.OK)
        {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        if (lum.getBody() < 400)
        {
            res = "on";
        }
        try{
        URL url = new URL("http://" + ip + "/led" + res);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        int responseCode = connection.getResponseCode();
        }
        catch(Exception e) {
            e.printStackTrace();
        }
        return new ResponseEntity<String>(res, HttpStatus.OK);
    }

    @GetMapping("/manageLcd/{id}")
    public ResponseEntity<?> manageLcd(@PathVariable int id)
    {
        String res = "off";
        ResponseEntity<Float> hum = restTemplate.getForEntity(humidityUrl + String.valueOf(id) + "/la",Float.class);
        if (hum.getStatusCode() != HttpStatus.OK)
        {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        if (hum.getBody() > 70)
        {
            res = "on";
        }
        try{
        URL url = new URL("http://" + ip + "/vmc" + res);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        int responseCode = connection.getResponseCode();
        }
        catch(Exception e) {
            e.printStackTrace();
        }
        return new ResponseEntity<String>(res, HttpStatus.OK);
    }
}