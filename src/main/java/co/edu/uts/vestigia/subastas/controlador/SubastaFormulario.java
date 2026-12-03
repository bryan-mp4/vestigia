package co.edu.uts.vestigia.subastas.controlador;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public class SubastaFormulario {

    @NotNull(message = "Selecciona un objeto.")
    private Long objetoId;

    @NotNull(message = "El precio base es obligatorio.")
    @Positive(message = "El precio base debe ser mayor que cero.")
    private Long precioBaseCop;

    @NotNull(message = "El incremento mínimo es obligatorio.")
    @Positive(message = "El incremento mínimo debe ser mayor que cero.")
    private Long incrementoMinimoCop;

    @NotNull(message = "La fecha de inicio es obligatoria.")
    private LocalDateTime inicio;

    @NotNull(message = "La fecha de fin es obligatoria.")
    private LocalDateTime fin;

    public Long getObjetoId() {
        return objetoId;
    }

    public void setObjetoId(Long objetoId) {
        this.objetoId = objetoId;
    }

    public Long getPrecioBaseCop() {
        return precioBaseCop;
    }

    public void setPrecioBaseCop(Long precioBaseCop) {
        this.precioBaseCop = precioBaseCop;
    }

    public Long getIncrementoMinimoCop() {
        return incrementoMinimoCop;
    }

    public void setIncrementoMinimoCop(Long incrementoMinimoCop) {
        this.incrementoMinimoCop = incrementoMinimoCop;
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public void setInicio(LocalDateTime inicio) {
        this.inicio = inicio;
    }

    public LocalDateTime getFin() {
        return fin;
    }

    public void setFin(LocalDateTime fin) {
        this.fin = fin;
    }
}
