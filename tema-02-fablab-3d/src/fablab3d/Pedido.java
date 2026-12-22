package fablab3d;

import java.time.Instant;

public class Pedido {
    private final String clienteId;
    private final Material material;
    private final Instant horaLlegada;

    public Pedido(String clienteId, Material material) {
        this.clienteId = clienteId;
        this.material = material;
        this.horaLlegada = Instant.now();
    }

    public String getClienteId() {
        return clienteId;
    }

    public Material getMaterial() {
        return material;
    }

    public Instant getHoraLlegada() {
        return horaLlegada;
    }

    @Override
    public String toString() {
        return clienteId + " [" + material.name() + ", " + material.getTiempoImpresionMs() + " ms]";
    }
}