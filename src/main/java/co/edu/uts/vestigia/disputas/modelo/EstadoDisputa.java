package co.edu.uts.vestigia.disputas.modelo;

public enum EstadoDisputa {
    ABIERTA("Abierta"),
    EN_REVISION("En revisión"),
    RESUELTA("Resuelta");

    private final String etiqueta;

    EstadoDisputa(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
