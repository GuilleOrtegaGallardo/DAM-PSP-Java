package fablab3d;

import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicBoolean;

public class Impresora3D implements Runnable {
    private final String id;
    private final BlockingQueue<Pedido> colaPedidos;
    private final Semaphore semaforoImpresoras;
    private final Map<String, EnumMap<Material, Integer>> estadisticasPorImpresora;
    private final AtomicBoolean ejecutando;
    private final Object lockLog;

    public Impresora3D(
            String id,
            BlockingQueue<Pedido> colaPedidos,
            Semaphore semaforoImpresoras,
            Map<String, EnumMap<Material, Integer>> estadisticasPorImpresora,
            AtomicBoolean ejecutando,
            Object lockLog) {
        this.id = id;
        this.colaPedidos = colaPedidos;
        this.semaforoImpresoras = semaforoImpresoras;
        this.estadisticasPorImpresora = estadisticasPorImpresora;
        this.ejecutando = ejecutando;
        this.lockLog = lockLog;
    }

    @Override
    public void run() {
        while (ejecutando.get() || !colaPedidos.isEmpty()) {
            Pedido pedido = null;
            boolean permisoAdquirido = false;

            try {
                pedido = colaPedidos.take();
                semaforoImpresoras.acquire();
                permisoAdquirido = true;

                log("[ASIGNACIÓN] Cliente " + pedido.getClienteId()
                        + " asignado a " + id
                        + " | Material: " + pedido.getMaterial()
                        + " | Pendientes en cola: " + colaPedidos.size());

                log("[" + id + "] INICIO de impresión -> Cliente: " + pedido.getClienteId()
                        + " | Material: " + pedido.getMaterial()
                        + " (" + pedido.getMaterial().getTiempoImpresionMs() + " ms)");

                Thread.sleep(pedido.getMaterial().getTiempoImpresionMs());

                registrarTrabajoCompletado(id, pedido.getMaterial());

                log("[" + id + "] FIN de impresión -> Cliente: " + pedido.getClienteId()
                        + " | Material: " + pedido.getMaterial());

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log("[" + id + "] Hilo interrumpido.");
                break;
            } finally {
                if (permisoAdquirido) {
                    semaforoImpresoras.release();
                }
            }
        }
        log("[" + id + "] Finalizada.");
    }

    private void registrarTrabajoCompletado(String impresoraId, Material material) {
        synchronized (estadisticasPorImpresora) {
            EnumMap<Material, Integer> mapaMateriales = estadisticasPorImpresora.get(impresoraId);
            mapaMateriales.put(material, mapaMateriales.get(material) + 1);
        }
    }

    private void log(String mensaje) {
        synchronized (lockLog) {
            System.out.println(mensaje);
        }
    }
}