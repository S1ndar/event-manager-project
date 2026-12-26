package dev.event_manager.handler;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class LocationErrorHandlerJUnitTests {
    private final LocationErrorHandler handler = new LocationErrorHandler();

    @Test
    void shouldMapDataIntegrityViolationToBadRequest() {
        var response = handler.handleDataIntegrityViolation(
                new DataIntegrityViolationException("duplicate location name")
        );

        assertEquals(400, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals("Conflict", response.getBody().message());
        assertEquals("Location with this name already exists", response.getBody().detailedMessage());
    }

    @Test
    void shouldNotExposeUnexpectedExceptionMessage() {
        var response = handler.handlerException(
                new RuntimeException("sensitive database details")
        );

        assertEquals(500, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals("Server Error", response.getBody().message());
        assertEquals("Internal server error", response.getBody().detailedMessage());
    }
}
