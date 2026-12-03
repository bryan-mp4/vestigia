package co.edu.uts.vestigia.disputas.modelo;

public enum ResolucionDisputa {
    A_FAVOR_COMPRADOR("A favor del comprador"),
    A_FAVOR_VENDEDOR("A favor del vendedor"),
    ACUERDO("Acuerdo entre las partes");

    private final String etiqueta;

    ResolucionDisputa(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
