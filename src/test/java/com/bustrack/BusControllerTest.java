package com.bustrack;

import com.bustrack.controller.BusController;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class BusControllerTest {
    @Test
    void statusReturnsSuccessMessage() {
        assertEquals("BusTrack Application is Running Successfully!", new BusController().status());
    }
}
