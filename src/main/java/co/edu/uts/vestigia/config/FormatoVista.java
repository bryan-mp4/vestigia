package co.edu.uts.vestigia.config;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Component("formato")
public class FormatoVista {

    private static final ZoneId ZONA_COLOMBIA = ZoneId.of("America/Bogota");
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm", Locale.forLanguageTag("es-CO"));

    public String dinero(Long valor) {
        if (valor == null) {
            valor = 0L;
        }
        String numero = String.format(Locale.forLanguageTag("es-CO"), "%,d", valor).replace(',', '.');
        return "$ " + numero + " COP";
    }

    public String tiempoRestante(Instant fin, Clock clock) {
        if (fin == null || clock == null) {
            return "Sin definir";
        }
        Duration duracion = Duration.between(Instant.now(clock), fin);
        if (duracion.isNegative() || duracion.isZero()) {
            return "Finalizada";
        }
        long dias = duracion.toDays();
        long horas = duracion.toHours() % 24;
        long minutos = duracion.toMinutes() % 60;
        if (dias > 0) {
            return dias + " d " + horas + " h";
        }
        if (horas > 0) {
            return horas + " h " + minutos + " min";
        }
        return minutos + " min";
    }

    public String fecha(Instant instante) {
        if (instante == null) {
            return "";
        }
        return instante.atZone(ZONA_COLOMBIA).format(FORMATO_FECHA);
    }

    public String enmascararNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return "";
        }
        String limpio = nombre.trim();
        if (limpio.length() <= 2) {
            return limpio.charAt(0) + "***";
        }
        return limpio.substring(0, 2) + "***" + limpio.substring(limpio.length() - 1);
    }

    public String iconoCategoria(String nombre) {
        if (nombre == null) {
            return "bi-collection";
        }
        return switch (nombre) {
            case "Monedas" -> "bi-coin";
            case "Documentos" -> "bi-file-earmark-text";
            case "Mapas" -> "bi-map";
            case "Cerámica" -> "bi-cup-hot";
            case "Armas antiguas decorativas" -> "bi-shield";
            case "Joyería antigua" -> "bi-gem";
            case "Fotografía histórica" -> "bi-camera";
            default -> "bi-collection";
        };
    }
}
