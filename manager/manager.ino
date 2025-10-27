
#include <ChainableLED.h>
#include <Wire.h>
#include "DHT.h"
#include "rgb_lcd.h"
#include <ESP8266WiFi.h>
#include <ESP8266HTTPClient.h>
#include <Grove_LED_Bar.h>
#include <ESP8266WebServer.h>

Grove_LED_Bar bar(3,2,0, LED_BAR_10);
rgb_lcd lcd;
bool LEDstatus = LOW;
bool VMCstatus = LOW;
int thresholdHumidity = 0;
int thresholdLuminosity = 0;

int buttonState = 0;

#define NUM_LEDS  1
#define DHTTYPE DHT11
#define BUTTON D3
#define SENSOR A0
#define DHTTYPE DHT11
#define DHTPIN D5

const char* ssid = "iPhone de Caroline";
const char* password = "Scremenieu1";
String serverName = "http://172.20.10.6";
String urlLed = serverName + ":9091/LED/";
String urlLuminosity = serverName + ":9092/Luminosity/";
String urlHumidity = serverName + ":9093/Humidity/";
String urlTemperature = serverName + ":9095/Temperature/";
unsigned long lastTime = 0;
unsigned long timerDelay = 5000;
String cptIdHumidity = "2";
String cptIdLuminosity = "2";
String cptIdLED = "2";
String cptIdTemperature = "2";
ChainableLED leds(D7, D8, NUM_LEDS);
ESP8266WebServer server(80);
DHT dht(DHTPIN, DHTTYPE);

//LED and VMC gestion
void handle_OnConnect() {
  LEDstatus = LOW;
  VMCstatus = LOW;
  int humThreshold = 0;
  int lumThreshold = 0;

  if (server.hasArg("humidity")) {
    humThreshold = server.arg("humidity").toInt();
    // Update the thresholdHumidity variable with the new value
    thresholdHumidity = humThreshold;
  }

  if (server.hasArg("luminosity")) {
    lumThreshold = server.arg("luminosity").toInt();
    // Update the thresholdLuminosity variable with the new value
    thresholdLuminosity = lumThreshold;
  }

  server.send(200, "text/html", SendHTML(false, false, thresholdHumidity, thresholdLuminosity));
}


void handle_ledon() {
  LEDstatus = HIGH;
  server.send(200, "text/html", SendHTML(true, VMCstatus, thresholdHumidity, thresholdLuminosity)); 
}

void handle_NotFound(){
  server.send(404, "text/plain", "Not found");
}

void handle_ledoff() {
  LEDstatus = LOW;
  server.send(200, "text/html", SendHTML(false, VMCstatus, thresholdHumidity, thresholdLuminosity)); 
}

void handle_vmcon() {
  VMCstatus = HIGH;
  server.send(200, "text/html", SendHTML(LEDstatus, true, thresholdHumidity, thresholdLuminosity)); 
}

void handle_vmcoff() {
  VMCstatus = LOW;
  server.send(200, "text/html", SendHTML(LEDstatus, false, thresholdHumidity, thresholdLuminosity)); 
}

String SendHTML(bool led, bool vmc, float humThreshold, int lumThreshold){
  String ptr = "<!DOCTYPE html>\n";
  ptr +="<html>\n";
  ptr +="<head>\n";
  ptr +="<title>Control</title>\n";
  ptr +="</head>\n";
  ptr +="<body>\n";
  ptr +="<h1>Control</h1>\n";
  ptr +="<p>Click to switch LED and VMC on and off.</p>\n";
  ptr +="<form method=\"get\">\n";
  if(led)
    ptr +="<input type=\"button\" value=\"LED OFF\" onclick=\"window.location.href='/ledoff'\">\n";
  else
    ptr +="<input type=\"button\" value=\"LED ON\" onclick=\"window.location.href='/ledon'\">\n";

  if(vmc)
    ptr +="<input type=\"button\" value=\"VMC OFF\" onclick=\"window.location.href='/vmcoff'\">\n";
  else
    ptr +="<input type=\"button\" value=\"VMC ON\" onclick=\"window.location.href='/vmcon'\">\n";

  ptr +="<br><br>\n";
  ptr +="Threshold Humidity: <input type=\"number\" name=\"humidity\" value=\"" + String(humThreshold) + "\">\n";
  ptr +="<input type=\"submit\" value=\"Set\">\n";
  ptr +="<br><br>\n";
  ptr +="Threshold Luminosity: <input type=\"number\" name=\"luminosity\" value=\"" + String(lumThreshold) + "\">\n";
  ptr +="<input type=\"submit\" value=\"Set\">\n";

  ptr +="</form>\n";
  ptr +="</body>\n";
  ptr +="</html>\n";
  return ptr;
}


void setup()
{
  delay(10000);
  Serial.begin(115200); 
  pinMode(BUTTON, INPUT);
  pinMode(SENSOR, INPUT);
  WiFi.begin(ssid, password);
  Serial.println("Connecting");
  while(WiFi.status() != WL_CONNECTED) {
    delay(500);
    Serial.print(".");
  }
  Serial.println("");
  Serial.print("Connected to WiFi network with IP Address: ");
  Serial.println(WiFi.localIP());
  Serial.println("Timer set to 5 seconds (timerDelay variable), it will take 5 seconds before publishing the first reading.");
  bar.begin();
  bar.setGreenToRed(true);
  leds.init();
  dht.begin();
  Wire.begin();
  bar.begin();
  // LCD
  lcd.begin(16,2);
  lcd.setCursor(0,0);
  lcd.print("valeur normale, VMC :");
  lcd.setCursor(0,1);
  lcd.print("faible vitesse");
  lcd.setCursor(0,0);
  WiFiClient client;
  HTTPClient http;
  //Luminosity
  String createPath = urlLuminosity + "addSensor";
  http.begin(client, createPath.c_str());
  http.addHeader("Content-Type", "application/json");
  String httpRequestData = "{\"id\":" + cptIdLuminosity + ",\"luminosityHisto\":[]}";           
  int httpResponseCodeCreation = http.POST(httpRequestData);
  if (httpResponseCodeCreation!=201) {
    Serial.print("Error during LED creation: ");
    Serial.println(httpResponseCodeCreation);
  }
  http.end();
  //LED
  createPath = urlLed + "addSensor";
  http.begin(client, createPath.c_str());
  http.addHeader("Content-Type", "application/json");
  httpRequestData = "{\"id\":" + cptIdLED + ",\"ledhisto\":[]}";           
  httpResponseCodeCreation = http.POST(httpRequestData);
  if (httpResponseCodeCreation!=201) {
    Serial.print("Error during LED creation: ");
    Serial.println(httpResponseCodeCreation);
  }
  http.end();
  //Humidity
  createPath = urlHumidity + "addSensor";
  http.begin(client, createPath.c_str());
  http.addHeader("Content-Type", "application/json");
  httpRequestData = "{\"id\":" + cptIdHumidity+ ",\"humidityHisto\":[]}";           
  httpResponseCodeCreation = http.POST(httpRequestData);
  if (httpResponseCodeCreation!=201) {
    Serial.print("Error during humidity creation: ");
    Serial.println(httpResponseCodeCreation);
  }
  http.end();
  //Temperature
  createPath = urlTemperature + "addSensor";
  http.begin(client, createPath.c_str());
  http.addHeader("Content-Type", "application/json");
  httpRequestData = "{\"id\":" + cptIdTemperature + ",\"temperatureHisto\":[]}";           
  httpResponseCodeCreation = http.POST(httpRequestData);
  if (httpResponseCodeCreation!=201) {
    Serial.print("Error during temperature creation: ");
    Serial.println(httpResponseCodeCreation);
  }
  http.end();
  //Server
  Serial.println(WiFi.localIP());

  server.on("/", handle_OnConnect);
  server.on("/ledon", handle_ledon);
  server.on("/ledoff", handle_ledoff);
  server.onNotFound(handle_NotFound);
  server.on("/vmcon", handle_vmcon);
  server.on("/vmcoff", handle_vmcoff);
  if (server.hasArg("humidity")) {
    thresholdHumidity = server.arg("humidity").toFloat();
  }
  if (server.hasArg("luminosity")) {
    thresholdLuminosity = server.arg("luminosity").toInt();
  }
  server.begin();
  Serial.println("HTTP server started");
  delay(1000);
}

void loop()
{
  server.handleClient();
  float temp_hum_val[2] = {0};
  dht.readTempAndHumidity(temp_hum_val);
  int valueLum = analogRead(SENSOR);
  buttonState = digitalRead(BUTTON);

  //si la luminosité est inférieur à 400
  if (valueLum < thresholdLuminosity)
  {
    LEDstatus = 1;
  }
  // else {
  //   LEDstatus = 0;
  // }
  // if (buttonState == 1)
  // {
  //   if(LEDstatus == 1)
  //   {
  //     LEDstatus = 0;
  //   }
  //   else
  //   {
  //     LEDstatus = 1;
  //   }
  // }
  if(LEDstatus == 1)
  {
    leds.setColorRGB(0, 255, 255, 255);
  }
  else
  {
    leds.setColorRGB(0, 0, 0, 0);
  }
  if (temp_hum_val[0] > thresholdHumidity)
  {
    VMCstatus = 1;
  }
  else {
    VMCstatus = 0;
  }
  //Activation VMC
  if (VMCstatus == 0)
  {
    lcd.begin(16,2);
    lcd.setCursor(0,0);
    lcd.print("valeur normale, VMC :");
    lcd.setCursor(0,1);
    lcd.print("faible vitesse");
    lcd.setCursor(0,0);
  }
  else
  {
    lcd.begin(16,2);
    lcd.setCursor(0,0);
    lcd.print("valeur elevee, VMC :");
    lcd.setCursor(0,1);
    lcd.print("forte vitesse");
    lcd.setCursor(0,0);
  }
  if ((millis() - lastTime) > timerDelay) {
    //Check WiFi connection status
    if(WiFi.status()== WL_CONNECTED){
      WiFiClient client;
      HTTPClient http;
      // Add luminosity value
      String addLuminosity = urlLuminosity + "addValue/" + cptIdLuminosity;
      http.begin(client, addLuminosity.c_str());
      http.addHeader("Content-Type", "application/json");
      String rqAddLuminosity = String(valueLum);           
      int responseAddLuminosity = http.POST(rqAddLuminosity);
      if (responseAddLuminosity!=201) {
        Serial.print("error while adding luminosity: ");
        Serial.println(responseAddLuminosity);
      }
      http.end();
      //Add LED value
      String addLED = urlLed + "addValue/" + cptIdLED;
      http.begin(client, addLED.c_str());
      http.addHeader("Content-Type", "application/json");
      int rqAddLED = 0;
      if (LEDstatus)
      {
        rqAddLED = 1;
      } 
      int responseAddLED = http.POST(String(rqAddLED));
      if (responseAddLED!=201) {
        Serial.print("error while adding LED: ");
        Serial.println(responseAddLED);
      }
      http.end();
      // Add humidity value
      String addHumidity = urlHumidity + "addValue/" + cptIdHumidity;
      http.begin(client, addHumidity.c_str());
      http.addHeader("Content-Type", "application/json");
      String rqAddHumidity = String(temp_hum_val[0]);          
      int responseAddHumidity = http.POST(rqAddHumidity);
      if (responseAddHumidity!=201) {
        Serial.print("error while adding humidity: ");
        Serial.println(responseAddHumidity);
      }
      http.end();
      // Add temperature value
      String addTemperature = urlTemperature + "addValue/" + cptIdTemperature;
      http.begin(client, addTemperature.c_str());
      http.addHeader("Content-Type", "application/json");
      String rqAddTemperature = String(temp_hum_val[1]);           
      int responseAddTemperature = http.POST(rqAddTemperature);
      if (responseAddTemperature!=201) {
        Serial.print("error while adding temperature: ");
        Serial.println(responseAddTemperature);
      }
      http.end();
    }
    else {
      Serial.println("WiFi Disconnected");
    }
    lastTime = millis();
  }
  delay(1000);
}
