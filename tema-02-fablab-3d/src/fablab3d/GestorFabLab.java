package fablab3d;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicBoolean;

public class GestorFabLab {
    public static final int NUM_IMPRESORAS = 3;

    private final BlockingQueue<Pedido> colaPedidos;
    private final Semaphore semaforoImpresoras;
    private final Map<String, EnumMap<Material, Integer>> estadisticasPorImpresora;
    private final List<Thread> hilosImpresoras;
    private final AtomicBoolean ejecutando;
    private final Object lockLog;

    public GestorFabLab() {
        this.colaPedidos = new LinkedBlockingQueue<>();
        this.semaforoImpresoras = new Semaphore(NUM_IMPRESORAS, true);
        this.estadisticasPorImpresora = new LinkedHashMap<>();
        this.hilosImpresoras = new ArrayList<>();
        this.ejecutando = new AtomicBoolean(true);
        this.lockLog = new Object();

        inicializarEstadisticas();
        inicializarImpresoras();
    }

    private void inicializarEstadisticas() {
        synchronized (estadisticasPorImpresora) {
            for (int i = 1; i <= NUM_IMPRESORAS; i++) {
                String impId = "IMP-" + i;
                EnumMap<Material, Integer> conteo = new EnumMap<>(Material.class);
                for (Material m : Material.values()) {
                    conteo.put(m, 0);
                }
                estadisticasPorImpresora.put(impId, conteo);
            }
        }
    }

    private void inicializarImpresoras() {
        for (int i = 1; i <= NUM_IMPRESORAS; i++) {
            String impId = "IMP-" + i;
            Impresora3D tarea = new Impresora3D(
                    impId,
                    colaPedidos,
                    semaforoImpresoras,
                    estadisticasPorImpresora,
                    ejecutando,
                    lockLog
            );
            Thread hilo = new Thread(tarea, "Hilo-" + impId);
            hilosImpresoras.add(hilo);
            hilo.start();
        }
    }

    public void encolarPedido(Pedido pedido) throws InterruptedException {
        colaPedidos.put(pedido);
        synchronized (lockLog) {
            System.out.println("[COLA] Llega " + pedido.getClienteId()
                    + " con material " + pedido.getMaterial()
                    + " | Tamaño actual de cola: " + colaPedidos.size());
        }
    }

    public void cerrarYEsperarFinalizacion() throws InterruptedException {
        ejecutando.set(false);
        while (!colaPedidos.isEmpty() || semaforoImpresoras.availablePermits() < NUM_IMPRESORAS) {
            Thread.sleep(100);
        }
        for (Thread hilo : hilosImpresoras) {
            hilo.interrupt();
        }
        for (Thread hilo : hilosImpresoras) {
            hilo.join();
        }
    }

    public void imprimirResumenFinal() {
        synchronized (lockLog) {
            System.out.println("\n================ RESUMEN FINAL DEL FABLAB ================");
            int totalGeneral = 0;

            synchronized (estadisticasPorImpresora) {
                for (Map.Entry<String, EnumMap<Material, Integer>> entry : estadisticasPorImpresora.entrySet()) {
                    String impId = entry.getKey();
                    EnumMap<Material, Integer> materiales = entry.getValue();

                    int pla = materiales.get(Material.PLA);
                    int petg = materiales.get(Material.PETG);
                    int abs = materiales.get(Material.ABS);
                    int subtotal = pla + petg + abs;
                    totalGeneral += subtotal;

                    System.out.printf("%s -> Total: %d | PLA: %d | PETG: %d | ABS: %d%n",
                            impId, subtotal, pla, petg, abs);
                }
            }

            System.out.println("----------------------------------------------------------");
            System.out.println("Total de trabajos completados: " + totalGeneral);
            System.out.println("==========================================================");
        }
    }
}