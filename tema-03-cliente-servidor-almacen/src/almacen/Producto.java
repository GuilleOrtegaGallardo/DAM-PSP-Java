package almacen;

import java.util.Locale;

public class Producto {
    private final String codigo;
    private final String nombre;
    private final int stock;
    private final double precio;

    public Producto(String codigo, String nombre, int stock, double precio) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.stock = stock;
        this.precio = precio;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public int getStock() {
        return stock;
    }

    public double getPrecio() {
        return precio;
    }

    public String formatearResumen() {
        return String.format(Locale.US, "%s - %s - Stock: %d - Precio: %.2f€",
                codigo, nombre, stock, precio);
    }

    public String formatearDetalle() {
        return String.format(Locale.US,
                "Código: %s%nNombre: %s%nStock: %d unidades%nPrecio: %.2f€",
                codigo, nombre, stock, precio);
    }
}