package co.edu.uts.vestigia.catalogo.modelo;

import co.edu.uts.vestigia.usuarios.modelo.Usuario;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Entity
@Table(name = "objeto")
public class Objeto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vendedor_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_objeto_vendedor"))
    private Usuario vendedor;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_objeto_categoria"))
    private Categoria categoria;

    @NotBlank
    @Size(max = 120)
    @Column(name = "nombre", nullable = false, length = 120)
    private String nombre;

    @NotBlank
    @Size(max = 2000)
    @Column(name = "descripcion", nullable = false, length = 2000)
    private String descripcion;

    @NotBlank
    @Size(max = 200)
    @Column(name = "epoca_origen", nullable = false, length = 200)
    private String epocaOrigen;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "estado_conservacion", nullable = false, length = 20)
    private EstadoConservacion estadoConservacion;

    @NotNull
    @Positive
    @Column(name = "precio_base_cop", nullable = false)
    private Long precioBaseCop;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 30)
    private EstadoObjeto estado = EstadoObjeto.PENDIENTE_REVISION;

    @NotNull
    @Column(name = "creado_en", nullable = false, updatable = false)
    private Instant creadoEn;

    @NotNull
    @Column(name = "actualizado_en", nullable = false)
    private Instant actualizadoEn;

    @OneToMany(mappedBy = "objeto", cascade = CascadeType.PERSIST)
    private List<ImagenObjeto> imagenes = new ArrayList<>();

    protected Objeto() {
    }

    public Objeto(Usuario vendedor, Categoria categoria, String nombre, String descripcion,
                  String epocaOrigen, EstadoConservacion estadoConservacion, Long precioBaseCop) {
        this.vendedor = Objects.requireNonNull(vendedor);
        this.categoria = Objects.requireNonNull(categoria);
        this.nombre = Objects.requireNonNull(nombre).trim();
        this.descripcion = Objects.requireNonNull(descripcion).trim();
        this.epocaOrigen = Objects.requireNonNull(epocaOrigen).trim();
        this.estadoConservacion = Objects.requireNonNull(estadoConservacion);
        this.precioBaseCop = Objects.requireNonNull(precioBaseCop);
        this.estado = EstadoObjeto.PENDIENTE_REVISION;
    }

    @PrePersist
    private void alCrear() {
        Instant ahora = Instant.now();
        if (creadoEn == null) {
            creadoEn = ahora;
        }
        actualizadoEn = ahora;
    }

    @PreUpdate
    private void alActualizar() {
        actualizadoEn = Instant.now();
    }

    public boolean puedeEditarVendedor() {
        return estado == EstadoObjeto.PENDIENTE_REVISION
                || estado == EstadoObjeto.CAMBIOS_SOLICITADOS;
    }

    public boolean estaPendienteRevision() {
        return estado == EstadoObjeto.PENDIENTE_REVISION;
    }

    public void aprobar() {
        if (estado != EstadoObjeto.PENDIENTE_REVISION) {
            throw new IllegalStateException("Solo se pueden aprobar objetos pendientes de revisión.");
        }
        estado = EstadoObjeto.APROBADO;
    }

    public void rechazar() {
        if (estado != EstadoObjeto.PENDIENTE_REVISION) {
            throw new IllegalStateException("Solo se pueden rechazar objetos pendientes de revisión.");
        }
        estado = EstadoObjeto.RECHAZADO;
    }

    public void solicitarCambios() {
        if (estado != EstadoObjeto.PENDIENTE_REVISION) {
            throw new IllegalStateException("Solo se pueden solicitar cambios a objetos pendientes de revisión.");
        }
        estado = EstadoObjeto.CAMBIOS_SOLICITADOS;
    }

    public void actualizarDatos(String nombre, String descripcion, String epocaOrigen,
                                EstadoConservacion estadoConservacion, Categoria categoria,
                                Long precioBaseCop) {
        if (!puedeEditarVendedor()) {
            throw new IllegalStateException("El objeto no está disponible para edición.");
        }
        this.nombre = Objects.requireNonNull(nombre).trim();
        this.descripcion = Objects.requireNonNull(descripcion).trim();
        this.epocaOrigen = Objects.requireNonNull(epocaOrigen).trim();
        this.estadoConservacion = Objects.requireNonNull(estadoConservacion);
        this.categoria = Objects.requireNonNull(categoria);
        this.precioBaseCop = Objects.requireNonNull(precioBaseCop);
        this.estado = EstadoObjeto.PENDIENTE_REVISION;
    }

    public void agregarImagen(ImagenObjeto imagen) {
        Objects.requireNonNull(imagen);
        if (imagenes.size() >= 5) {
            throw new IllegalStateException("Un objeto no puede tener más de cinco imágenes.");
        }
        if (!imagen.cumpleReglasDeArchivo()) {
            throw new IllegalArgumentException("La imagen debe ser JPG o PNG y no superar 5 MB.");
        }
        if (imagenes.stream().anyMatch(actual -> actual.getOrden().equals(imagen.getOrden()))) {
            throw new IllegalArgumentException("El orden de la imagen ya está en uso.");
        }
        imagenes.add(imagen);
        imagen.asociarA(this);
    }

    public void validarParaPublicar() {
        if (!categoria.isActiva()) {
            throw new IllegalStateException("La categoría está inactiva.");
        }
        if (imagenes.isEmpty() || imagenes.size() > 5
                || imagenes.stream().anyMatch(imagen -> !imagen.cumpleReglasDeArchivo())) {
            throw new IllegalStateException("El objeto requiere entre una y cinco imágenes JPG o PNG válidas.");
        }
        if (precioBaseCop <= 0) {
            throw new IllegalStateException("El precio base debe ser mayor que cero.");
        }
    }

    public Long getId() {
        return id;
    }

    public Usuario getVendedor() {
        return vendedor;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getEpocaOrigen() {
        return epocaOrigen;
    }

    public EstadoConservacion getEstadoConservacion() {
        return estadoConservacion;
    }

    public Long getPrecioBaseCop() {
        return precioBaseCop;
    }

    public EstadoObjeto getEstado() {
        return estado;
    }

    public Instant getCreadoEn() {
        return creadoEn;
    }

    public Instant getActualizadoEn() {
        return actualizadoEn;
    }

    public List<ImagenObjeto> getImagenes() {
        return List.copyOf(imagenes);
    }

    public Optional<ImagenObjeto> getPrimeraImagen() {
        return imagenes.stream()
                .min(Comparator.comparing(ImagenObjeto::getOrden));
    }
}
