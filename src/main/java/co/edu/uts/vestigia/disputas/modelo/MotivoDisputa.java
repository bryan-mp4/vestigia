package co.edu.uts.vestigia.disputas.modelo;

public enum MotivoDisputa {
    NO_COINCIDE("El objeto no coincide con la descripción"),
    PAGO("No se completó el pago"),
    ENTREGA("No se entregó el objeto"),
    OTRO("Otro motivo");

    private final String etiqueta;

    MotivoDisputa(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
