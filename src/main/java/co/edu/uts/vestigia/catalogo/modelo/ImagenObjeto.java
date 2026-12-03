package co.edu.uts.vestigia.catalogo.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "imagen_objeto", uniqueConstraints = {
        @UniqueConstraint(name = "uk_imagen_objeto_orden", columnNames = {"objeto_id", "orden"})
})
public class ImagenObjeto {

    private static final long TAMANO_MAXIMO_BYTES = 5L * 1024 * 1024;
    private static final Set<String> TIPOS_PERMITIDOS = Set.of("image/jpeg", "image/png");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "objeto_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_imagen_objeto_objeto"))
    private Objeto objeto;

    @NotBlank
    @Size(max = 500)
    @Column(name = "ruta_relativa", nullable = false, length = 500)
    private String rutaRelativa;

    @NotBlank
    @Size(max = 255)
    @Column(name = "nombre_original", nullable = false, length = 255)
    private String nombreOriginal;

    @NotBlank
    @Size(max = 30)
    @Column(name = "tipo_mime", nullable = false, length = 30)
    private String tipoMime;

    @NotNull
    @Positive
    @Column(name = "tamano_bytes", nullable = false)
    private Long tamanoBytes;

    @NotNull
    @Min(1)
    @Max(5)
    @Column(name = "orden", nullable = false)
    private Short orden;

    @NotNull
    @Column(name = "creada_en", nullable = false, updatable = false)
    private Instant creadaEn;

    protected ImagenObjeto() {
    }

    public ImagenObjeto(String rutaRelativa, String nombreOriginal, String tipoMime,
                        Long tamanoBytes, Short orden) {

        this.rutaRelativa = Objects.requireNonNull(rutaRelativa).trim();
        this.nombreOriginal = Objects.requireNonNull(nombreOriginal).trim();
        this.tipoMime = Objects.requireNonNull(tipoMime).trim().toLowerCase(Locale.ROOT);
        this.tamanoBytes = Objects.requireNonNull(tamanoBytes);
        this.orden = Objects.requireNonNull(orden);
    }

    @PrePersist
    private void alCrear() {

        if (creadaEn == null) {
            creadaEn = Instant.now();
        }
        if (tipoMime != null) {
            tipoMime = tipoMime.toLowerCase(Locale.ROOT);
        }
    }

    public boolean cumpleReglasDeArchivo() {
        return TIPOS_PERMITIDOS.contains(tipoMime)
                && tamanoBytes != null
                && tamanoBytes > 0
                && tamanoBytes <= TAMANO_MAXIMO_BYTES
                && orden != null
                && orden >= 1
                && orden <= 5;
    }

    void asociarA(Objeto objeto) {
        this.objeto = Objects.requireNonNull(objeto);
    }

    public Long getId() {
        return id;
    }

    public Objeto getObjeto() {
        return objeto;
    }

    public String getRutaRelativa() {
        return rutaRelativa;
    }

    public String getNombreOriginal() {
        return nombreOriginal;
    }

    public String getTipoMime() {
        return tipoMime;
    }

    public Long getTamanoBytes() {
        return tamanoBytes;
    }

    public Short getOrden() {
        return orden;
    }

    public Instant getCreadaEn() {
        return creadaEn;
    }
}
