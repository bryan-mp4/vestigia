package co.edu.uts.vestigia;

import co.edu.uts.vestigia.catalogo.modelo.Categoria;
import co.edu.uts.vestigia.catalogo.modelo.EstadoObjeto;
import co.edu.uts.vestigia.catalogo.modelo.Objeto;
import co.edu.uts.vestigia.catalogo.repositorio.CategoriaRepositorio;
import co.edu.uts.vestigia.catalogo.repositorio.ObjetoRepositorio;
import co.edu.uts.vestigia.subastas.modelo.Puja;
import co.edu.uts.vestigia.subastas.modelo.Subasta;
import co.edu.uts.vestigia.subastas.repositorio.NotificacionRepositorio;
import co.edu.uts.vestigia.subastas.repositorio.PujaRepositorio;
import co.edu.uts.vestigia.subastas.repositorio.SeguimientoRepositorio;
import co.edu.uts.vestigia.subastas.repositorio.SubastaRepositorio;
import co.edu.uts.vestigia.usuarios.modelo.NombreRol;
import co.edu.uts.vestigia.usuarios.modelo.Rol;
import co.edu.uts.vestigia.usuarios.modelo.Usuario;
import co.edu.uts.vestigia.usuarios.repositorio.RolRepositorio;
import co.edu.uts.vestigia.usuarios.repositorio.UsuarioRepositorio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
class CoherenciaPujasTest {

    @Autowired
    private RolRepositorio rolRepositorio;
    @Autowired
    private UsuarioRepositorio usuarioRepositorio;
    @Autowired
    private CategoriaRepositorio categoriaRepositorio;
    @Autowired
    private ObjetoRepositorio objetoRepositorio;
    @Autowired
    private SubastaRepositorio subastaRepositorio;
    @Autowired
    private PujaRepositorio pujaRepositorio;
    @Autowired
    private SeguimientoRepositorio seguimientoRepositorio;
    @Autowired
    private NotificacionRepositorio notificacionRepositorio;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void preparar() {
        notificacionRepositorio.deleteAllInBatch();
        seguimientoRepositorio.deleteAllInBatch();
        pujaRepositorio.deleteAllInBatch();
        subastaRepositorio.deleteAllInBatch();
        objetoRepositorio.deleteAll();
        categoriaRepositorio.deleteAll();
        usuarioRepositorio.deleteAll();

        var rolVendedor = rolRepositorio.findByNombre(NombreRol.VENDEDOR).orElseThrow();
        var rolComprador = rolRepositorio.findByNombre(NombreRol.COMPRADOR).orElseThrow();
        var vendedor = new Usuario(rolVendedor, "Vendedor", "vendedor2@test.test", passwordEncoder.encode("Vestigia2026"));
        usuarioRepositorio.save(vendedor);
        var comprador1 = new Usuario(rolComprador, "Comprador1", "c1@test.test", passwordEncoder.encode("Vestigia2026"));
        var comprador2 = new Usuario(rolComprador, "Comprador2", "c2@test.test", passwordEncoder.encode("Vestigia2026"));
        usuarioRepositorio.save(comprador1);
        usuarioRepositorio.save(comprador2);

        var categoria = new Categoria("Monedas Test");
        categoriaRepositorio.save(categoria);

        var objeto = new Objeto(vendedor, categoria, "Objeto", "Descripcion suficiente para la prueba.",
                "Siglo XX", co.edu.uts.vestigia.catalogo.modelo.EstadoConservacion.BUENO, 100000L);
        setEstado(objeto, EstadoObjeto.APROBADO);
        objetoRepositorio.save(objeto);

        Instant inicio = Instant.parse("2026-11-10T10:00:00Z");
        Instant fin = Instant.parse("2026-11-12T10:00:00Z");
        var subasta = new Subasta(objeto, 100000L, 5000L, inicio, fin,
                co.edu.uts.vestigia.subastas.modelo.EstadoSubasta.FINALIZADA);
        subasta = subastaRepositorio.saveAndFlush(subasta);

        // pujas coherentes
        long monto = 100000L;
        Instant fecha = inicio.plusSeconds(3600);
        var compradores = List.of(comprador1, comprador2);
        for (int i = 0; i < 5; i++) {
            var c = compradores.get(i % compradores.size());
            if (i > 0) monto += 5000L * (1 + (i % 2));
            var puja = new Puja(subasta, c, monto, fecha);
            pujaRepositorio.save(puja);
            fecha = fecha.plusSeconds(3600);
        }
    }

    private void setEstado(Objeto objeto, EstadoObjeto estado) {
        try {
            java.lang.reflect.Field campo = Objeto.class.getDeclaredField("estado");
            campo.setAccessible(true);
            campo.set(objeto, estado);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @Transactional
    void pujasCoherentes() {
        var subasta = subastaRepositorio.findAll().get(0);
        var pujas = pujaRepositorio.findBySubasta_IdOrderByMontoCopDesc(subasta.getId());
        // ordenar por fecha para verificar crecimiento
        pujas.sort(java.util.Comparator.comparing(Puja::getFechaHora));
        long incremento = subasta.getIncrementoMinimoCop();
        long anterior = 0;
        Instant fechaAnterior = null;
        for (Puja p : pujas) {
            assertTrue(p.getMontoCop() >= subasta.getPrecioBaseCop() || p != pujas.get(0));
            assertTrue(p.getComprador().getId() != subasta.getObjeto().getVendedor().getId());
            if (fechaAnterior != null) {
                assertTrue(p.getFechaHora().isAfter(fechaAnterior) || p.getFechaHora().equals(fechaAnterior));
                assertTrue(p.getMontoCop() >= anterior + incremento);
            }
            anterior = p.getMontoCop();
            fechaAnterior = p.getFechaHora();
        }
    }
}
