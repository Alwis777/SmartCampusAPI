package com.smartcampus.dao;

import com.smartcampus.model.Room;
import com.smartcampus.model.Sensor;
import com.smartcampus.model.SensorReading;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// In-memory database using HashMaps.
// Static fields so data persists across all requests.
public class DataStore {

    private static final Map<String, Room>              rooms    = new ConcurrentHashMap<>();
    private static final Map<String, Sensor>            sensors  = new ConcurrentHashMap<>();
    private static final Map<String, List<SensorReading>> readings = new ConcurrentHashMap<>();

    static {
        Room r1 = new Room("LIB-301", "Library Quiet Study",   50);
        Room r2 = new Room("CS-101",  "Computer Science Lab",  30);
        Room r3 = new Room("ENG-205", "Engineering Workshop",  25);
        rooms.put(r1.getId(), r1);
        rooms.put(r2.getId(), r2);
        rooms.put(r3.getId(), r3);

        Sensor s1 = new Sensor("TEMP-001", "Temperature", "ACTIVE",       22.5, "LIB-301");
        Sensor s2 = new Sensor("CO2-001",  "CO2",         "ACTIVE",      412.0, "CS-101");
        Sensor s3 = new Sensor("OCC-001",  "Occupancy",   "MAINTENANCE",   0.0, "ENG-205");
        sensors.put(s1.getId(), s1);
        sensors.put(s2.getId(), s2);
        sensors.put(s3.getId(), s3);

        r1.getSensorIds().add(s1.getId());
        r2.getSensorIds().add(s2.getId());
        r3.getSensorIds().add(s3.getId());

        readings.put(s1.getId(), new ArrayList<>());
        readings.put(s2.getId(), new ArrayList<>());
        readings.put(s3.getId(), new ArrayList<>());
    }

    public static Collection<Room>   getAllRooms()            { return rooms.values(); }
    public static Room               getRoomById(String id)   { return rooms.get(id); }
    public static void               addRoom(Room r)          { rooms.put(r.getId(), r); }
    public static boolean            deleteRoom(String id)    { return rooms.remove(id) != null; }

    public static Collection<Sensor> getAllSensors()          { return sensors.values(); }
    public static Sensor             getSensorById(String id) { return sensors.get(id); }
    public static void addSensor(Sensor s) {
        sensors.put(s.getId(), s);
        readings.putIfAbsent(s.getId(), new ArrayList<>());
    }

    public static List<SensorReading> getReadingsForSensor(String sensorId) {
        return readings.getOrDefault(sensorId, new ArrayList<>());
    }
    public static void addReading(String sensorId, SensorReading r) {
        readings.computeIfAbsent(sensorId, k -> new ArrayList<>()).add(r);
    }
}