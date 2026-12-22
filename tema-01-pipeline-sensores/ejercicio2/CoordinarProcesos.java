//package ejercicio2;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CoordinarProcesos {

    public static void main(String[] args) {
        if (args.length < 3) {
            System.err.println("Uso: java CoordinarProcesos <entrada.csv> <N> <salida_final.csv> [--minAlert=30.0]");
            System.exit(1);
        }

        Path entrada = Paths.get(args[0]);
        int numProcesos;
        try {
            numProcesos = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            System.err.println("El número de procesos N debe ser un entero válido.");
            System.exit(1);
            return;
        }

        if (numProcesos <= 0) {
            System.err.println("El número de procesos N debe ser mayor que 0.");
            System.exit(1);
        }

        Path salidaFinal = Paths.get(args[2]);
        String minAlertArg = null;

        for (int i = 3; i < args.length; i++) {
            if (args[i].startsWith("--minAlert=")) {
                minAlertArg = args[i];
            }
        }

        if (!Files.exists(entrada)) {
            System.err.println("No existe el fichero de entrada: " + entrada);
            System.exit(1);
        }

        List<String> lineasNoVacias;
        try {
            lineasNoVacias = new ArrayList<>();
            for (String l : Files.readAllLines(entrada, StandardCharsets.UTF_8)) {
                if (!l.trim().isEmpty()) {
                    lineasNoVacias.add(l);
                }
            }
        } catch (IOException e) {
            System.err.println("Error leyendo el fichero de entrada: " + e.getMessage());
            System.exit(1);
            return;
        }

        Path entradaIndexada = Paths.get("temp_entrada_indexada.csv");
        try {
            Files.write(entradaIndexada, lineasNoVacias, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Error creando fichero temporal: " + e.getMessage());
            System.exit(1);
        }

        int totalLineas = lineasNoVacias.size();
        int procesosEfectivos = Math.min(numProcesos, Math.max(1, totalLineas));
        List<Process> procesos = new ArrayList<>();
        List<Path> parciales = new ArrayList<>();

        String javaBin = Paths.get(System.getProperty("java.home"), "bin", "java").toString();
        String classpath = System.getProperty("java.class.path");

        int baseSize = totalLineas / procesosEfectivos;
        int resto = totalLineas % procesosEfectivos;
        int inicio = 0;

        for (int i = 0; i < procesosEfectivos; i++) {
            int tamTramo = baseSize + (i < resto ? 1 : 0);
            int fin = inicio + tamTramo;

            Path parcial = Paths.get("salida_parcial_" + i + ".csv");
            parciales.add(parcial);

            List<String> comando = new ArrayList<>();
            comando.add(javaBin);
            comando.add("-cp");
            comando.add(classpath);
            comando.add("TransformarLecturas");
            comando.add(entradaIndexada.toString());
            comando.add(parcial.toString());
            comando.add("--startLine=" + inicio);
            comando.add("--endLine=" + fin);
            if (minAlertArg != null) {
                comando.add(minAlertArg);
            }

            ProcessBuilder pb = new ProcessBuilder(comando);
            pb.inheritIO();

            try {
                System.out.printf(Locale.US, "Lanzando proceso %d (líneas %d a %d) -> %s%n",
                        i, inicio, fin, parcial.getFileName());
                procesos.add(pb.start());
            } catch (IOException e) {
                System.err.println("Error al lanzar el proceso " + i + ": " + e.getMessage());
                System.exit(1);
            }

            inicio = fin;
        }

        for (int i = 0; i < procesos.size(); i++) {
            try {
                int exitCode = procesos.get(i).waitFor();
                if (exitCode != 0) {
                    System.err.println("El proceso " + i + " terminó con código de error: " + exitCode);
                    System.exit(exitCode);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("Coordinación interrumpida mientras esperaba al proceso " + i);
                System.exit(1);
            }
        }

        if (salidaFinal.getParent() != null) {
            try {
                Files.createDirectories(salidaFinal.getParent());
            } catch (IOException e) {
                System.err.println("Error creando carpeta destino: " + e.getMessage());
                System.exit(1);
            }
        }

        try (BufferedWriter bw = Files.newBufferedWriter(salidaFinal, StandardCharsets.UTF_8)) {
            for (Path parcial : parciales) {
                if (Files.exists(parcial)) {
                    try (BufferedReader br = Files.newBufferedReader(parcial, StandardCharsets.UTF_8)) {
                        String linea;
                        while ((linea = br.readLine()) != null) {
                            bw.write(linea);
                            bw.newLine();
                        }
                    }
                }
            }
            System.out.println("Fusión completada en: " + salidaFinal);
        } catch (IOException e) {
            System.err.println("Error fusionando ficheros parciales: " + e.getMessage());
            System.exit(1);
        } finally {
            try {
                Files.deleteIfExists(entradaIndexada);
            } catch (IOException ignored) {
            }
        }
    }
}