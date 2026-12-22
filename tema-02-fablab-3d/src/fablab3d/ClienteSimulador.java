package fablab3d;

import java.util.concurrent.ThreadLocalRandom;

public class ClienteSimulador implements Runnable {
    private final String clienteId;
    private final GestorFabLab gestor;
    private final int retrasoMaximoLlegadaMs;

    public ClienteSimulador(String clienteId, GestorFabLab gestor, int retrasoMaximoLlegadaMs) {
        this.clienteId = clienteId;
        this.gestor = gestor;
        this.retrasoMaximoLlegadaMs = retrasoMaximoLlegadaMs;
    }

    @Override
    public void run() {
        try {
            if (retrasoMaximoLlegadaMs > 0) {
                long pausa = ThreadLocalRandom.current().nextLong(0, retrasoMaximoLlegadaMs + 1L);
                Thread.sleep(pausa);
            }
            Pedido pedido = new Pedido(clienteId, Material.aleatorio());
            gestor.encolarPedido(pedido);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("[COLA] Cliente " + clienteId + " interrumpido.");
        }
    }
}