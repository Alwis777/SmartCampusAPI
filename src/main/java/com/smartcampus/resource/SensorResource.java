package com.smartcampus.resource;

import com.smartcampus.dao.DataStore;
import com.smartcampus.exception.LinkedResourceNotFoundException;
import com.smartcampus.model.Room;
import com.smartcampus.model.Sensor;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

// Handles all sensor operations at /api/v1/sensors
@Path("/sensors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorResource {

    // Optional ?type= filter
    @GET
    public Response getAllSensors(@QueryParam("type") String type) {
        List<Sensor> list = new ArrayList<>(DataStore.getAllSensors());
        if (type != null && !type.trim().isEmpty()) {
            list = list.stream()
                       .filter(s -> s.getType().equalsIgnoreCase(type))
                       .collect(Collectors.toList());
        }
        return Response.ok(list).build();
    }

    // Validates roomId exists before saving
    @POST
    public Response createSensor(Sensor sensor) {
        if (sensor.getId() == null || sensor.getId().trim().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"message\":\"Sensor id is required.\"}").build();
        }
        Room room = DataStore.getRoomById(sensor.getRoomId());
        if (room == null) {
            throw new LinkedResourceNotFoundException(
                "roomId '" + sensor.getRoomId() + "' does not exist. Create the room first."
            );
        }
        if (DataStore.getSensorById(sensor.getId()) != null) {
            return Response.status(Response.Status.CONFLICT)
                    .entity("{\"message\":\"Sensor ID already exists.\"}").build();
        }
        DataStore.addSensor(sensor);
        room.getSensorIds().add(sensor.getId());
        return Response.status(Response.Status.CREATED)
                .entity(sensor)
                .header("Location", "/api/v1/sensors/" + sensor.getId())
                .build();
    }

    // Sub-resource locator - delegates readings to its own class
    @Path("/{sensorId}/readings")
    public SensorReadingResource getReadingResource(@PathParam("sensorId") String sensorId) {
        return new SensorReadingResource(sensorId);
    }
}