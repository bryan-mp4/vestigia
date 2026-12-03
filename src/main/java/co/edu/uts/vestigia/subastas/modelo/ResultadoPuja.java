package co.edu.uts.vestigia.subastas.modelo;

public record ResultadoPuja(boolean exito, String motivo, Puja puja, Long montoMinimo) {

    public static ResultadoPuja exito(Puja puja, Long montoMinimo) {
        return new ResultadoPuja(true, null, puja, montoMinimo);
    }

    public static ResultadoPuja rechazo(String motivo, Long montoMinimo) {
        return new ResultadoPuja(false, motivo, null, montoMinimo);
    }
}
