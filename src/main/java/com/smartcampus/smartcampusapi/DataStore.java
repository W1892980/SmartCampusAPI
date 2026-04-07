package com.smartcampus.smartcampusapi;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DataStore {
    public static Map<String, Room> rooms = new HashMap<>();
    public static Map<String, Sensor> sensors = new HashMap<>();
    public static Map<String, List<SensorReading>> readings = new HashMap<>();

    static {
        Room r1 = new Room("LIB-301", "Library Quiet Study", 50);
        rooms.put(r1.getId(), r1);

        Room r2 = new Room("CS-201", "Computer Science Lab", 30);
        rooms.put(r2.getId(), r2);

        Sensor s1 = new Sensor("TEMP-001", "Temperature", "ACTIVE", 22.5, "LIB-301");
        sensors.put(s1.getId(), s1);
        r1.getSensorIds().add(s1.getId());

        Sensor s2 = new Sensor("CO2-001", "CO2", "ACTIVE", 400.0, "LIB-301");
        sensors.put(s2.getId(), s2);
        r1.getSensorIds().add(s2.getId());

        Sensor s3 = new Sensor("OCC-001", "Occupancy", "MAINTENANCE", 0.0, "CS-201");
        sensors.put(s3.getId(), s3);
        r2.getSensorIds().add(s3.getId());

        readings.put("TEMP-001", new ArrayList<>());
        readings.put("CO2-001", new ArrayList<>());
        readings.put("OCC-001", new ArrayList<>());
    }
}