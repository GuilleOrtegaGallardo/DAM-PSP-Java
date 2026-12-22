package almacen;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ServidorAlmacen {

    private static final int PUERTO = 5000;
    private static final String RUTA_CSV = "productos.csv";
    private static final String FIN_RESPUESTA = "<<FIN_RESPUESTA>>";

    public static void main(String[] args) {
        System.out.println("Servidor iniciado en el puerto " + PUERTO + "...");
        System.out.println("Cargando archivo " + RUTA_CSV + "...");

        List<Producto> productos = cargarProductos(RUTA_CSV);
        System.out.println("Productos cargados: " + productos.size());

        try (ServerSocket serverSocket = new ServerSocket(PUERTO)) {
            Socket clienteSocket = serverSocket.accept();
            System.out.println("\nCliente conectado desde: " + clienteSocket.getInetAddress());

            try (
                Socket socketCerrable = clienteSocket;
                InputStream in = socketCerrable.getInputStream();
                OutputStream out = socketCerrable.getOutputStream();
                BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
                PrintWriter writer = new PrintWriter(out, true, StandardCharsets.UTF_8)
            ) {
                String linea;
                boolean continuar = true;

                while (continuar && (linea = reader.readLine()) != null) {
                    String comandoRaw = linea.trim();
                    if (comandoRaw.isEmpty()) {
                        enviarRespuesta(writer, "ERROR: Comando vacío.");
                        continue;
                    }

                    System.out.println("\n[COMANDO] " + comandoRaw);

                    String[] partes = comandoRaw.split("\\s+");
                    String accion = partes[0].toUpperCase();

                    switch (accion) {
                        case "LISTA":
                            if (partes.length != 1) {
                                System.out.println("ERROR: Uso incorrecto de LISTA.");
                                enviarRespuesta(writer, "ERROR: El comando LISTA no admite parámetros.");
                            } else {
                                System.out.println("Enviando lista completa de productos...");
                                if (productos.isEmpty()) {
                                    enviarRespuesta(writer, "No hay productos registrados en el almacén.");
                                } else {
                                    StringBuilder sb = new StringBuilder();
                                    for (int i = 0; i < productos.size(); i++) {
                                        sb.append(productos.get(i).formatearResumen());
                                        if (i < productos.size() - 1) {
                                            sb.append("\n");
                                        }
                                    }
                                    enviarRespuesta(writer, sb.toString());
                                }
                            }
                            break;

                        case "STOCK":
                            if (partes.length != 2) {
                                System.out.println("ERROR: Formato inválido para STOCK.");
                                enviarRespuesta(writer, "ERROR: Uso correcto -> STOCK <codigo>");
                            } else {
                                String codigo = partes[1];
                                System.out.println("Consultando stock del producto: " + codigo);
                                Producto p = buscarProductoPorCodigo(productos, codigo);
                                if (p == null) {
                                    System.out.println("ERROR: Código de producto no existente -> " + codigo);
                                    enviarRespuesta(writer, "ERROR: El producto con código " + codigo + " no existe.");
                                } else {
                                    enviarRespuesta(writer, "Stock disponible de " + p.getCodigo() + ": " + p.getStock() + " unidades.");
                                }
                            }
                            break;

                        case "PRECIO":
                            if (partes.length != 2) {
                                System.out.println("ERROR: Formato inválido para PRECIO.");
                                enviarRespuesta(writer, "ERROR: Uso correcto -> PRECIO <codigo>");
                            } else {
                                String codigo = partes[1];
                                System.out.println("Consultando precio del producto: " + codigo);
                                Producto p = buscarProductoPorCodigo(productos, codigo);
                                if (p == null) {
                                    System.out.println("ERROR: Código de producto no existente -> " + codigo);
                                    enviarRespuesta(writer, "ERROR: El producto con código " + codigo + " no existe.");
                                } else {
                                    enviarRespuesta(writer, String.format(Locale.US,
                                            "Precio de %s: %.2f€", p.getCodigo(), p.getPrecio()));
                                }
                            }
                            break;

                        case "INFO":
                            if (partes.length != 2) {
                                System.out.println("ERROR: Formato inválido para INFO.");
                                enviarRespuesta(writer, "ERROR: Uso correcto -> INFO <codigo>");
                            } else {
                                String codigo = partes[1];
                                System.out.println("Mostrando información completa del producto " + codigo);
                                Producto p = buscarProductoPorCodigo(productos, codigo);
                                if (p == null) {
                                    System.out.println("ERROR: Código de producto no existente -> " + codigo);
                                    enviarRespuesta(writer, "ERROR: El producto con código " + codigo + " no existe.");
                                } else {
                                    enviarRespuesta(writer, p.formatearDetalle());
                                }
                            }
                            break;

                        case "FIN":
                            if (partes.length != 1) {
                                System.out.println("ERROR: Uso incorrecto de FIN.");
                                enviarRespuesta(writer, "ERROR: El comando FIN no admite parámetros.");
                            } else {
                                System.out.println("Cliente solicita finalizar conexión.");
                                enviarRespuesta(writer, "Conexión finalizada. Gracias por usar el sistema.");
                                continuar = false;
                            }
                            break;

                        default:
                            System.out.println("ERROR: Comando no reconocido -> " + comandoRaw);
                            enviarRespuesta(writer, "ERROR: Comando no reconocido. Comandos válidos: LISTA, STOCK <codigo>, PRECIO <codigo>, INFO <codigo>, FIN.");
                            break;
                    }
                }

                System.out.println("Cerrando conexión...");
            }

            System.out.println("Servidor finalizado.");
        } catch (IOException e) {
            System.err.println("Error de entrada/salida en el servidor: " + e.getMessage());
        }
    }

    private static List<Producto> cargarProductos(String ruta) {
        List<Producto> lista = new ArrayList<>();
        File archivo = new File(ruta);

        if (!archivo.exists()) {
            System.err.println("Aviso: No se encontró el archivo '" + ruta + "' en " + archivo.getAbsolutePath());
            return lista;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(archivo, StandardCharsets.UTF_8))) {
            String linea;
            boolean esCabecera = true;
            int numLinea = 0;

            while ((linea = br.readLine()) != null) {
                numLinea++;
                linea = linea.trim();
                if (linea.isEmpty()) {
                    continue;
                }
                if (esCabecera) {
                    esCabecera = false;
                    if (linea.toLowerCase().startsWith("codigo;")) {
                        continue;
                    }
                }

                String[] campos = linea.split(";");
                if (campos.length != 4) {
                    System.err.println("Aviso: Línea " + numLinea + " con formato incorrecto omitida: " + linea);
                    continue;
                }

                try {
                    String codigo = campos[0].trim();
                    String nombre = campos[1].trim();
                    int stock = Integer.parseInt(campos[2].trim());
                    double precio = Double.parseDouble(campos[3].trim());
                    lista.add(new Producto(codigo, nombre, stock, precio));
                } catch (NumberFormatException e) {
                    System.err.println("Aviso: Error numérico en la línea " + numLinea + " omitida: " + linea);
                }
            }
        } catch (IOException e) {
            System.err.println("Error al leer el archivo CSV: " + e.getMessage());
        }

        return lista;
    }

    private static Producto buscarProductoPorCodigo(List<Producto> productos, String codigo) {
        for (Producto p : productos) {
            if (p.getCodigo().equalsIgnoreCase(codigo)) {
                return p;
            }
        }
        return null;
    }

    private static void enviarRespuesta(PrintWriter writer, String mensaje) {
        writer.println(mensaje);
        writer.println(FIN_RESPUESTA);
    }
}