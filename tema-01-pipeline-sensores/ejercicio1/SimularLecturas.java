//package ejercicio1;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Random;

public class SimularLecturas {

    private static final String[] SENSORES = {"S1", "S2", "S3", "S4", "S5"};
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void main(String[] args) {
        Random random = new Random();
        LocalDateTime baseTime = LocalDateTime.of(2025, 10, 1, 9, 0, 0);

        for (int i = 0; i < 50; i++) {
            String sensorId = SENSORES[random.nextInt(SENSORES.length)];
            LocalDateTime ts = baseTime.plusSeconds(random.nextInt(7200) - 3600);
            String timestamp = ts.format(FORMATTER);

            double valor;
            // Casos fuera de rango para probar que LimpiarYOrdenarLecturas los descarta
            if (i == 7) {
                valor = -25.40; // Menor que -20
            } else if (i == 19) {
                valor = 64.25;  // Mayor que 60
            } else {
                valor = -5.0 + random.nextDouble() * 45.0;
            }

            // Línea mal formada (falta el campo valor) para comprobar el filtrado
            if (i == 13) {
                System.out.println(sensorId + ";" + timestamp);
                continue;
            }

            System.out.printf(Locale.US, "%s;%s;%.2f%n", sensorId, timestamp, valor);
        }
    }
}