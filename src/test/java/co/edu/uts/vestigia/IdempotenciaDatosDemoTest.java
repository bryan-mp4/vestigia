package co.edu.uts.vestigia;

import co.edu.uts.vestigia.config.DatosDemo;
import co.edu.uts.vestigia.subastas.repositorio.SubastaRepositorio;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles({"dev", "test"})
@EnabledIfSystemProperty(named = "vestigia.mariadb.integration", matches = "true")
class IdempotenciaDatosDemoTest {

    @Autowired
    private DatosDemo datosDemo;

    @Autowired
    private SubastaRepositorio subastaRepositorio;

    @Test
    void ejecutarDosVecesNoDuplica() throws Exception {
        long antes = subastaRepositorio.count();
        datosDemo.run();
        datosDemo.run();
        long despues = subastaRepositorio.count();
        assertEquals(antes, despues);
    }
}
