package com.smartcampus.exception;

import com.smartcampus.model.ErrorMessage;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

// Catches LinkedResourceNotFoundException and returns 422 Unprocessable Entity
@Provider
public class LinkedResourceNotFoundExceptionMapper
        implements ExceptionMapper<LinkedResourceNotFoundException> {
    @Override
    public Response toResponse(LinkedResourceNotFoundException ex) {
        ErrorMessage error = new ErrorMessage(422, ex.getMessage(),
                "https://smartcampus.api/docs/errors#linked-resource-not-found");
        return Response.status(422)
                .type(MediaType.APPLICATION_JSON).entity(error).build();
    }
}