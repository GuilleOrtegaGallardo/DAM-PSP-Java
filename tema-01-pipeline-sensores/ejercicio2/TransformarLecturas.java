//package ejercicio2;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

public class TransformarLecturas {

    private static final DateTimeFormatter TS_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void main(String[] args) {
        if (args.length < 2) {
            System.err.println("Uso: java TransformarLecturas <entrada.csv> <salida.csv> [--minAlert=30.0] [--startLine=0] [--endLine=-1]");
            System.exit(1);
        }

        Path entrada = Paths.get(args[0]);
        Path salida = Paths.get(args[1]);
        double minAlert = 30.0;
        int startLine = 0;
        int endLine = -1;

        for (int i = 2; i < args.length; i++) {
            String arg = args[i];
            if (arg.startsWith("--minAlert=")) {
                minAlert = Double.parseDouble(arg.substring("--minAlert=".length()).replace(',', '.'));
            } else if (arg.startsWith("--startLine=")) {
                startLine = Integer.parseInt(arg.substring("--startLine=".length()));
            } else if (arg.startsWith("--endLine=")) {
                endLine = Integer.parseInt(arg.substring("--endLine=".length()));
            }
        }

        if (!Files.exists(entrada)) {
            System.err.println("No existe el fichero de entrada: " + entrada);
            System.exit(1);
        }

        if (salida.getParent() != null) {
            try {
                Files.createDirectories(salida.getParent());
            } catch (IOException e) {
                System.err.println("No se pudo crear el directorio de salida: " + e.getMessage());
                System.exit(1);
            }
        }

        try (BufferedReader br = Files.newBufferedReader(entrada, StandardCharsets.UTF_8);
             BufferedWriter bw = Files.newBufferedWriter(salida, StandardCharsets.UTF_8)) {

            String linea;
            int indiceLinea = 0;

            while ((linea = br.readLine()) != null) {
                if (indiceLinea < startLine) {
                    indiceLinea++;
                    continue;
                }
                if (endLine >= 0 && indiceLinea >= endLine) {
                    break;
                }
                indiceLinea++;

                String limpia = linea.trim();
                if (limpia.isEmpty()) {
                    continue;
                }

                String[] partes = limpia.split(";", -1);
                if (partes.length < 3) {
                    continue;
                }

                String sensorId = partes[0].trim();
                String timestampStr = partes[1].trim();
                String valorStr = partes[2].trim().replace(',', '.');

                if (sensorId.isEmpty() || timestampStr.isEmpty() || valorStr.isEmpty()) {
                    continue;
                }

                try {
                    LocalDateTime.parse(timestampStr, TS_FORMATTER);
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

                double valorNorm = Math.round(valor * 100.0) / 100.0;
                String estado = (valorNorm >= minAlert) ? "ALERTA" : "OK";

                bw.write(String.format(Locale.US, "%s;%s;%.2f;%s%n",
                        sensorId, timestampStr, valorNorm, estado));
            }
        } catch (IOException e) {
            System.err.println("Error procesando ficheros: " + e.getMessage());
            System.exit(1);
        }
    }
}