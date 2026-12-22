//package ejercicio1;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class LimpiarYOrdenarLecturas {

    private static final DateTimeFormatter TS_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    static class Lectura {
        final String sensorId;
        final String timestampStr;
        final LocalDateTime timestamp;
        final double valor;

        Lectura(String sensorId, String timestampStr, LocalDateTime timestamp, double valor) {
            this.sensorId = sensorId;
            this.timestampStr = timestampStr;
            this.timestamp = timestamp;
            this.valor = valor;
        }

        String toCsv() {
            return String.format(Locale.US, "%s;%s;%.2f", sensorId, timestampStr, valor);
        }
    }

    public static void main(String[] args) {
        List<Lectura> lecturasValidas = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(System.in, StandardCharsets.UTF_8))) {

            String linea;
            while ((linea = br.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty()) {
                    continue;
                }

                String[] partes = linea.split(";", -1);
                if (partes.length != 3) {
                    continue;
                }

                String sensorId = partes[0].trim();
                String timestampStr = partes[1].trim();
                String valorStr = partes[2].trim().replace(',', '.');

                if (sensorId.isEmpty() || timestampStr.isEmpty() || valorStr.isEmpty()) {
                    continue;
                }

                LocalDateTime ts;
                try {
                    ts = LocalDateTime.parse(timestampStr, TS_FORMATTER);
                } catch (DateTimeParseException e) {
                    continue;
                }

                double valor;
                try {
                    valor = Double.parseDouble(valorStr);
                } catch (NumberFormatException e) {
                    continue;
                }

                if (Double.isNaN(valor) || Double.isInfinite(valor) || valor < -20.0 || valor > 60.0) {
                    continue;
                }

                double valorNormalizado = Math.round(valor * 100.0) / 100.0;
                lecturasValidas.add(new Lectura(sensorId, timestampStr, ts, valorNormalizado));
            }
        } catch (IOException e) {
            System.err.println("Error leyendo STDIN: " + e.getMessage());
            System.exit(1);
        }

        lecturasValidas.sort(
                Comparator.comparing((Lectura l) -> l.sensorId)
                        .thenComparing(l -> l.timestamp)
        );

        for (Lectura l : lecturasValidas) {
            System.out.println(l.toCsv());
        }
    }
}