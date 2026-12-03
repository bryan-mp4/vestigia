package co.edu.uts.vestigia;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@EnabledIfSystemProperty(named = "vestigia.mariadb.integration", matches = "true")
class MigracionSprint1IntegracionTest {

    @Autowired
    private Flyway flyway;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private javax.sql.DataSource dataSource;

    @Test
    void flywayMigraYHibernateValidaElEsquemaDelSprint1() throws Exception {
        assertNotNull(flyway.info().current());
        assertEquals(MigrationState.SUCCESS, flyway.info().current().getState());
        assertEquals(5L, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM rol", Long.class));

        Set<String> tablas = new HashSet<>();
        try (Connection conexion = dataSource.getConnection()) {
            DatabaseMetaData metadata = conexion.getMetaData();
            try (ResultSet resultado = metadata.getTables(
                    conexion.getCatalog(), null, "%", new String[]{"TABLE"})) {
                while (resultado.next()) {
                    tablas.add(resultado.getString("TABLE_NAME").toLowerCase(Locale.ROOT));
                }
            }
        }

        assertTrue(tablas.containsAll(Set.of("rol", "usuario", "categoria", "objeto", "imagen_objeto")));
    }
}
