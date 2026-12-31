package ma.uca.code212;

import java.time.Duration;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public record BilanReservations(long minutes, int equipes, Map<String, Long> parMateriel,
                                Optional<Reservation> plusLongue) {
    public BilanReservations {
        parMateriel = Map.copyOf(parMateriel);
    }

    public static BilanReservations calculer(List<Reservation> reservations) {
        var zone = ZoneId.of("Africa/Casablanca");
        var durees = new HashMap<String, Long>();
        var demandeurs = new java.util.HashSet<String>();
        long total = 0;
        long maximum = -1;
        Reservation recordDuree = null;
        for (var reservation : reservations) {
            long duree = Duration.between(reservation.debut().atZone(zone),
                    reservation.fin().atZone(zone)).toMinutes();
            total += duree;
            demandeurs.add(reservation.demandeur());
            durees.merge(reservation.materiel(), duree, Long::sum);
            if (duree > maximum) {
                maximum = duree;
                recordDuree = reservation;
            }
        }
        return new BilanReservations(total, demandeurs.size(), durees, Optional.ofNullable(recordDuree));
    }

    public long minutesPour(String materiel) {
        return parMateriel.getOrDefault(materiel, 0L);
    }

    public double pourcentage(String materiel) {
        if (minutes == 0) {
            return 0.0;
        }
        return 100.0 * minutesPour(materiel) / minutes;
    }

    public double moyenneParEquipe() {
        if (equipes == 0) {
            return 0.0;
        }
        return (double) minutes / equipes;
    }
}
