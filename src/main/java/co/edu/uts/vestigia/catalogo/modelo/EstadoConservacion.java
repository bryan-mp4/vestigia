package co.edu.uts.vestigia.catalogo.modelo;

public enum EstadoConservacion {
    EXCELENTE("Excelente"),
    BUENO("Bueno"),
    REGULAR("Regular"),
    DETERIORADO("Deteriorado");

    private final String valorPersistido;

    EstadoConservacion(String valorPersistido) {
        this.valorPersistido = valorPersistido;
    }

    public String getValorPersistido() {
        return valorPersistido;
    }
}
