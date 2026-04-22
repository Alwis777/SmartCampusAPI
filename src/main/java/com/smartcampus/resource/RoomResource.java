package com.smartcampus.resource;

import com.smartcampus.dao.DataStore;
import com.smartcampus.exception.RoomNotEmptyException;
import com.smartcampus.model.Room;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;

// Handles all room operations at /api/v1/rooms
@Path("/rooms")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RoomResource {

    @GET
    public Response getAllRooms() {
        List<Room> list = new ArrayList<>(DataStore.getAllRooms());
        return Response.ok(list).build();
    }

    @POST
    public Response createRoom(Room room) {
        if (room.getId() == null || room.getId().trim().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"message\":\"Room id is required.\"}").build();
        }
        if (DataStore.getRoomById(room.getId()) != null) {
            return Response.status(Response.Status.CONFLICT)
                    .entity("{\"message\":\"Room ID already exists.\"}").build();
        }
        DataStore.addRoom(room);
        return Response.status(Response.Status.CREATED)
                .entity(room)
                .header("Location", "/api/v1/rooms/" + room.getId())
                .build();
    }

    @GET
    @Path("/{roomId}")
    public Response getRoomById(@PathParam("roomId") String roomId) {
        Room room = DataStore.getRoomById(roomId);
        if (room == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"message\":\"Room not found: " + roomId + "\"}").build();
        }
        return Response.ok(room).build();
    }

    // Blocked if room has sensors - throws 409 via exception mapper
    @DELETE
    @Path("/{roomId}")
    public Response deleteRoom(@PathParam("roomId") String roomId) {
        Room room = DataStore.getRoomById(roomId);
        if (room == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"message\":\"Room not found: " + roomId + "\"}").build();
        }
        if (!room.getSensorIds().isEmpty()) {
            throw new RoomNotEmptyException(
                "Cannot delete room '" + roomId + "'. It has "
                + room.getSensorIds().size() + " sensor(s) still assigned: "
                + room.getSensorIds()
            );
        }
        DataStore.deleteRoom(roomId);
        return Response.noContent().build();
    }
}