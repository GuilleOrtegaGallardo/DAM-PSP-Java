package fablab3d;

import java.util.ArrayList;
import java.util.List;

public class MainFabLab {
    public static void main(String[] args) {
        int numeroClientes = 20;//int numeroClientes = 3;//int numeroClientes = 10;
        int retrasoMaximoLlegadaMs = 300;

        GestorFabLab gestor = new GestorFabLab();
        List<Thread> hilosClientes = new ArrayList<>();

        for (int i = 1; i <= numeroClientes; i++) {
            String cliId = String.format("CLI-%03d", i);
            Thread hiloCliente = new Thread(
                    new ClienteSimulador(cliId, gestor, retrasoMaximoLlegadaMs),
                    "Hilo-" + cliId
            );
            hilosClientes.add(hiloCliente);
            hiloCliente.start();
        }

        try {
            for (Thread hiloCliente : hilosClientes) {
                hiloCliente.join();
            }
            gestor.cerrarYEsperarFinalizacion();
            gestor.imprimirResumenFinal();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Ejecución principal interrumpida.");
        }
    }
}