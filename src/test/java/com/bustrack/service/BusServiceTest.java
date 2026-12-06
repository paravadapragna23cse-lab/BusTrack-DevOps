package com.bustrack.service;

import com.bustrack.model.Bus;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;

class BusServiceTest {
    @Test void validBusIsAccepted() {
        assertDoesNotThrow(() -> BusService.validate(new Bus(null,"BUS-01","Madhurawada to ANITS","Demo Driver","Madhurawada","15 min","Running")));
    }
    @Test void invalidStatusIsRejected() {
        assertThrows(ResponseStatusException.class, () -> BusService.validate(new Bus(null,"BUS-01","Route","Driver","Stop","15 min","Unknown")));
    }
}
