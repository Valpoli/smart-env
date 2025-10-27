# SmartEnv — An IoT-Based Real-Time Environment Controller

![IoT Dashboard](./docs/iot_dashboard.png)

## Goal

Design and implement an automated system capable of monitoring and regulating, in real time, the environmental conditions of a room (temperature, humidity, and luminosity) using multiple sensors.
The system dynamically adapts its behavior based on live sensor data to maintain optimal comfort conditions.

---

## Technical Stack

Languages: Java, C++ (Arduino), JavaScript (Node-RED)
Frameworks: Spring Boot, Node-RED, Arduino Core (ESP32)
Visualization: Node-RED Dashboard
Build & Testing: Maven + JUnit
Hardware: NodeMCU (ESP32), DHT11 sensor, light sensor, LED, LCD display
Architecture: Microservices + IoT + Node-RED orchestration

---

## System Architecture

This project consists of:

* Four microservices — **humidity**, **LED**, **luminosity**, and **temperature** — each managing its respective sensor data.
* An **orchestrator** microservice responsible for coordinating all sensors and communicating with the Arduino NodeMCU.
* An **Arduino program** that communicates with the microservices and measures environmental data in real time.
* A **Node-RED flow** providing a visual dashboard to display sensor values and interact with the system in real time.

---

## Microservices Implementation

**For the four sensor microservices (humidity, LED, luminosity, temperature):**

* `GET /all` — returns the list of all sensors.
* `GET /{id}` — returns the sensor with the given ID, or an error if it does not exist.
* `GET /{id}/la` — returns the latest value captured by the sensor.
* `GET /{id}/ol` — returns the oldest recorded value for the sensor.
* `POST /addSensor` — adds a new sensor to the list (returns an error if the ID already exists).
* `POST /addValue/{id}` — adds a new measurement to the sensor with the given ID (returns an error if not found).

**For the LED microservice:**

* `GET /changeLed/{id}` — sends a request to the Arduino server to switch the LED state.

  * If `id = 1`, the LED is turned **on**.
  * Otherwise, it is turned **off**.

**For the orchestrator microservice:**

* `GET /manageLed/{id}` — retrieves the current luminosity value and decides whether to turn the LED on or off, sending a command to the Arduino accordingly.
* `GET /manageLcd/{id}` — retrieves the current humidity value and sends a command to the Arduino to update the LCD display message accordingly.

---

## Arduino Implementation

* Hosts a web server capable of receiving HTTP requests to control the LED or update the LCD display text.
* Periodically sends sensor data (humidity, luminosity, temperature) to the respective microservices.
* Uses threshold values for **humidity** and **luminosity** to determine whether to activate the LED or update the LCD message.
* These thresholds can be dynamically modified through the Node-RED dashboard (flows).
* Includes Wi-Fi configuration and HTTP communication using libraries such as `ESP8266WiFi` and `ESP8266HTTPClient`.

---

## Node-RED Flow Implementation

![Flow Diagram](./docs/flow_chart.png)

* Retrieves sensor data every two seconds from all four microservices and displays the values using **graphs** and **gauges**.
* Includes **“ON”** and **“OFF”** buttons that send HTTP requests to the **LED microservice** to control the LED manually.
* Provides **numeric input controls** to adjust the humidity and luminosity thresholds:

  * If humidity exceeds the threshold, the LCD displays a warning message and triggers ventilation (VMC).
  * If luminosity falls below the threshold, the LED turns on automatically.

---

## Startup Instructions

1. **Start the microservices**
   Navigate to each folder — `orchestrator`, `luminosity`, `LED`, `humidity`, `temperature` — and run:

   ```bash
   ./mvnw spring-boot:run
   ```

2. **Configure IP addresses**

   * In the **LED** microservice: replace the IP address at **line 119** with your current Arduino IP.
   * In the **Orchestrator** microservice: replace the IP address at **line 20** with your current Arduino IP.
   * In the **Arduino sketch**:

     * Update Wi-Fi credentials.
     * Set the correct IP addresses at **lines 27–29** for the microservices.

3. **Deploy the Arduino program**

   * Connect the sensors as described in the code.
   * Verify and upload the sketch to the NodeMCU board using the Arduino IDE.

4. **Launch Node-RED**

   * Start Node-RED in a new terminal:

     ```bash
     node-red
     ```
   * Open the provided URL (typically [http://localhost:1880](http://localhost:1880)).
   * Import the `flows.json` file.
   * Access the dashboard at `/ui` to monitor data and control the system interactively.