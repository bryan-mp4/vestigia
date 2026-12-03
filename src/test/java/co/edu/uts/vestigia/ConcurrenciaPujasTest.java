package co.edu.uts.vestigia;

import co.edu.uts.vestigia.catalogo.modelo.Categoria;
import co.edu.uts.vestigia.catalogo.modelo.EstadoObjeto;
import co.edu.uts.vestigia.catalogo.modelo.Objeto;
import co.edu.uts.vestigia.catalogo.repositorio.CategoriaRepositorio;
import co.edu.uts.vestigia.catalogo.repositorio.ObjetoRepositorio;
import co.edu.uts.vestigia.subastas.modelo.EstadoSubasta;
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
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(properties = "spring.main.allow-bean-definition-overriding=true")
class ConcurrenciaPujasTest {

    private static final Instant AHORA = Instant.parse("2026-11-19T12:00:00Z");

    @TestConfiguration
    static class RelojFijo {
        @Bean
        @Primary
        Clock clock() {
            return Clock.fixed(AHORA, ZoneOffset.UTC);
        }
    }

    @Autowired
    private PujaRepositorio pujaRepositorio;
    @Autowired
    private SeguimientoRepositorio seguimientoRepositorio;
    @Autowired
    private NotificacionRepositorio notificacionRepositorio;
    @Autowired
    private SubastaRepositorio subastaRepositorio;
    @Autowired
    private RolRepositorio rolRepositorio;
    @Autowired
    private UsuarioRepositorio usuarioRepositorio;
    @Autowired
    private CategoriaRepositorio categoriaRepositorio;
    @Autowired
    private ObjetoRepositorio objetoRepositorio;
    @Autowired
    private PasswordEncoder passwordEncoder;

    private Long subastaId;
    private List<Long> compradorIds;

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
        var vendedor = new Usuario(rolVendedor, "Vendedor", "vconc@test.test", passwordEncoder.encode("Vestigia2026"));
        usuarioRepositorio.save(vendedor);
        compradorIds = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            var c = new Usuario(rolComprador, "Comprador" + i, "cconc" + i + "@test.test", passwordEncoder.encode("Vestigia2026"));
            usuarioRepositorio.save(c);
            compradorIds.add(c.getId());
        }
        var categoria = new Categoria("Monedas");
        categoriaRepositorio.save(categoria);
        var objeto = new Objeto(vendedor, categoria, "Objeto", "Descripcion suficiente para la prueba.",
                "Siglo XX", co.edu.uts.vestigia.catalogo.modelo.EstadoConservacion.BUENO, 100000L);
        setEstado(objeto, EstadoObjeto.APROBADO);
        objetoRepositorio.save(objeto);

        var subasta = new Subasta(objeto, 100000L, 5000L,
                AHORA.minusSeconds(3600), AHORA.plusSeconds(3600), EstadoSubasta.ACTIVA);
        subasta = subastaRepositorio.saveAndFlush(subasta);
        subastaId = subasta.getId();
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
    void concurrenciaNoDuplicaGanador() throws Exception {
        int hilos = 5;
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(hilos);
        ExecutorService executor = Executors.newFixedThreadPool(hilos);

        for (int i = 0; i < hilos; i++) {
            final Long compradorId = compradorIds.get(i);
            executor.submit(() -> {
                try {
                    start.await();
                    pujaRepositorio.registrarPuja(subastaId, compradorId, 100000L);
                } catch (Exception ignored) {
                } finally {
                    done.countDown();
                }
            });
        }
        start.countDown();
        assertTrue(done.await(30, TimeUnit.SECONDS));
        executor.shutdown();

        var pujas = pujaRepositorio.findBySubasta_IdOrderByMontoCopDesc(subastaId);
        System.out.println("CONCURRENCIA pujas aceptadas = " + pujas.size());
        // solo una puja con el monto mínimo debería haberse aceptado
        long maxMonto = pujas.isEmpty() ? 0 : pujas.get(0).getMontoCop();
        // todas las pujas aceptadas deben tener montos distintos? al menos no más de una con el mismo monto máximo
        long ganadoras = pujas.stream().filter(p -> p.getMontoCop().equals(maxMonto)).count();
        assertEquals(1, ganadoras, "No debe haber dos pujas ganadoras con el mismo monto");
        assertTrue(pujas.size() >= 1, "Al menos una puja debe haberse registrado");
    }
}
