package fablab3d;

import java.util.concurrent.ThreadLocalRandom;

public enum Material {
    PLA(1800),
    PETG(2200),
    ABS(2600);

    private final long tiempoImpresionMs;

    Material(long tiempoImpresionMs) {
        this.tiempoImpresionMs = tiempoImpresionMs;
    }

    public long getTiempoImpresionMs() {
        return tiempoImpresionMs;
    }

    public static Material aleatorio() {
        Material[] valores = values();
        return valores[ThreadLocalRandom.current().nextInt(valores.length)];
    }
}