package co.edu.uts.vestigia.catalogo.controlador;

import co.edu.uts.vestigia.catalogo.modelo.EstadoConservacion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class ObjetoFormulario {

    @NotBlank(message = "El nombre es obligatorio.")
    @Size(max = 120, message = "El nombre no puede superar 120 caracteres.")
    private String nombre;

    @NotBlank(message = "La descripción es obligatoria.")
    @Size(max = 2000, message = "La descripción no puede superar 2000 caracteres.")
    private String descripcion;

    @NotBlank(message = "La época u origen es obligatorio.")
    @Size(max = 200, message = "La época u origen no puede superar 200 caracteres.")
    private String epocaOrigen;

    @NotNull(message = "Selecciona un estado de conservación.")
    private EstadoConservacion estadoConservacion;

    @NotNull(message = "Selecciona una categoría.")
    private Long categoriaId;

    @NotNull(message = "El precio base es obligatorio.")
    @Positive(message = "El precio base debe ser mayor que cero.")
    private Long precioBaseCop;

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getEpocaOrigen() {
        return epocaOrigen;
    }

    public void setEpocaOrigen(String epocaOrigen) {
        this.epocaOrigen = epocaOrigen;
    }

    public EstadoConservacion getEstadoConservacion() {
        return estadoConservacion;
    }

    public void setEstadoConservacion(EstadoConservacion estadoConservacion) {
        this.estadoConservacion = estadoConservacion;
    }

    public Long getCategoriaId() {
        return categoriaId;
    }

    public void setCategoriaId(Long categoriaId) {
        this.categoriaId = categoriaId;
    }

    public Long getPrecioBaseCop() {
        return precioBaseCop;
    }

    public void setPrecioBaseCop(Long precioBaseCop) {
        this.precioBaseCop = precioBaseCop;
    }
}
