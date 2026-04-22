package com.smartcampus.exception;

import com.smartcampus.model.ErrorMessage;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

// Catches RoomNotEmptyException n returns 409 Conflict
@Provider
public class RoomNotEmptyExceptionMapper implements ExceptionMapper<RoomNotEmptyException> {
    @Override
    public Response toResponse(RoomNotEmptyException ex) {
        ErrorMessage error = new ErrorMessage(409, ex.getMessage(),
                "https://smartcampus.api/docs/errors#room-not-empty");
        return Response.status(Response.Status.CONFLICT)
                .type(MediaType.APPLICATION_JSON).entity(error).build();
    }
}