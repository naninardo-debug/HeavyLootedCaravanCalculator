package org.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ParticipantTest {

    @Test
    void testParticipantInitialization() {
        Participant p = new Participant("TestUser");
        assertEquals("TestUser", p.getName());
        assertEquals(0.0, p.getTotalMaterials(), 0.001);
    }

    @Test
    void testAddMaterials() {
        Participant p = new Participant("Player1");
        p.addMaterials(50.5);
        assertEquals(50.5, p.getTotalMaterials(), 0.001);

        p.addMaterials(20.0);
        assertEquals(70.5, p.getTotalMaterials(), 0.001);
    }
}
