package almacen;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class ClienteAlmacen {

    private static final String HOST = "127.0.0.1";
    private static final int PUERTO = 5000;
    private static final String FIN_RESPUESTA = "<<FIN_RESPUESTA>>";

    public static void main(String[] args) {
        System.out.println("Conectando al servidor en " + HOST + ":" + PUERTO + "...");

        try (
            Socket socket = new Socket(HOST, PUERTO);
            InputStream in = socket.getInputStream();
            OutputStream out = socket.getOutputStream();
            BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            PrintWriter writer = new PrintWriter(out, true, StandardCharsets.UTF_8);
            Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)
        ) {
            System.out.println("Conexión establecida.");

            boolean salir = false;
            while (!salir) {
                mostrarMenu();
                System.out.print("Seleccione una opción: ");

                if (!scanner.hasNextLine()) {
                    break;
                }
                String opcion = scanner.nextLine().trim();

                String comando = null;
                switch (opcion) {
                    case "1":
                        comando = "LISTA";
                        break;

                    case "2": {
                        String codigo = solicitarCodigo(scanner);
                        if (codigo != null) {
                            comando = "STOCK " + codigo;
                        }
                        break;
                    }

                    case "3": {
                        String codigo = solicitarCodigo(scanner);
                        if (codigo != null) {
                            comando = "PRECIO " + codigo;
                        }
                        break;
                    }

                    case "4": {
                        String codigo = solicitarCodigo(scanner);
                        if (codigo != null) {
                            comando = "INFO " + codigo;
                        }
                        break;
                    }

                    case "5":
                        comando = "FIN";
                        salir = true;
                        break;

                    default:
                        System.out.println("Opción no válida. Por favor, elija entre 1 y 5.");
                        break;
                }

                if (comando != null) {
                    System.out.println("\n>> Enviando comando: " + comando);
                    writer.println(comando);

                    System.out.println("<< Respuesta del servidor:");
                    String respuesta = leerRespuestaCompleta(reader);
                    if (respuesta == null) {
                        System.out.println("El servidor cerró la conexión inesperadamente.");
                        break;
                    }
                    System.out.println(respuesta);
                }
            }

            System.out.println("\nCliente desconectado.");
        } catch (IOException e) {
            System.err.println("Error de comunicación con el servidor: " + e.getMessage());
        }
    }

    private static void mostrarMenu() {
        System.out.println("\n----------------------------------------");
        System.out.println("      MENÚ DE CONSULTA DE PRODUCTOS");
        System.out.println("----------------------------------------");
        System.out.println("1. Ver lista de productos");
        System.out.println("2. Consultar stock por código");
        System.out.println("3. Consultar precio por código");
        System.out.println("4. Información completa de un producto");
        System.out.println("5. Salir");
        System.out.println("----------------------------------------");
    }

    private static String solicitarCodigo(Scanner scanner) {
        System.out.print("Introduzca código del producto: ");
        if (!scanner.hasNextLine()) {
            return null;
        }
        String codigo = scanner.nextLine().trim();
        if (codigo.isEmpty()) {
            System.out.println("Error de validación: El código no puede estar vacío.");
            return null;
        }
        if (codigo.contains(" ")) {
            System.out.println("Error de validación: El código no puede contener espacios.");
            return null;
        }
        return codigo.toUpperCase();
    }

    private static String leerRespuestaCompleta(BufferedReader reader) throws IOException {
        StringBuilder sb = new StringBuilder();
        String linea;
        while ((linea = reader.readLine()) != null) {
            if (FIN_RESPUESTA.equals(linea)) {
                return sb.toString();
            }
            if (sb.length() > 0) {
                sb.append("\n");
            }
            sb.append(linea);
        }
        return sb.length() > 0 ? sb.toString() : null;
    }
}