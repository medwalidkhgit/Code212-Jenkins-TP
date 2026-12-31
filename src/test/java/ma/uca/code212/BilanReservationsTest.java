package ma.uca.code212;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BilanReservationsTest {
    @Test
    void aucunCreneau() {
        var bilan = BilanReservations.calculer(List.of());
        assertEquals(0, bilan.minutes());
        assertEquals(0.0, bilan.moyenneParEquipe());
        assertEquals(0.0, bilan.pourcentage("VR-01"));
        assertTrue(bilan.plusLongue().isEmpty());
    }

    @Test
    void cumuleLesDureesEtDistingueLesEquipes() {
        var service = new ServiceReservations();
        var d = LocalDateTime.of(2026, 12, 15, 9, 0);
        var longue = service.reserver("CAM-01", "A", d, d.plusMinutes(60));
        service.reserver("CAM-01", "A", d.plusMinutes(60), d.plusMinutes(90));
        service.reserver("VR-01", "B", d, d.plusMinutes(30));
        var bilan = BilanReservations.calculer(service.lister());
        assertEquals(120, bilan.minutes());
        assertEquals(2, bilan.equipes());
        assertEquals(60.0, bilan.moyenneParEquipe());
        assertEquals(90, bilan.minutesPour("CAM-01"));
        assertEquals(0, bilan.minutesPour("3D-01"));
        assertEquals(75.0, bilan.pourcentage("CAM-01"));
        assertEquals(longue, bilan.plusLongue().orElseThrow());
    }
}
