package co.edu.uts.vestigia;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

class FormulariosCsrfTest {

    private static final Pattern ETIQUETA_FORM = Pattern.compile("<form\\b[^>]*>", Pattern.DOTALL);

    @Test
    void todosLosFormulariosPostUsanThActionParaRecibirCsrf() throws IOException {
        List<String> errores = new ArrayList<>();
        try (Stream<Path> plantillas = Files.walk(Path.of("src/main/resources/templates"))) {
            for (Path plantilla : plantillas.filter(ruta -> ruta.toString().endsWith(".html")).toList()) {
                String contenido = Files.readString(plantilla);
                Matcher matcher = ETIQUETA_FORM.matcher(contenido);
                while (matcher.find()) {
                    String etiqueta = matcher.group();
                    if (esPost(etiqueta) && !etiqueta.contains("th:action")) {
                        errores.add(plantilla + ": " + etiqueta.replaceAll("\\s+", " "));
                    }
                }
            }
        }
        assertTrue(errores.isEmpty(),
                "Todo formulario POST debe usar th:action para que Spring Security inyecte el token CSRF:\n"
                        + String.join("\n", errores));
    }

    private boolean esPost(String etiqueta) {
        return etiqueta.matches("(?is).*method\\s*=\\s*[\"']?post[\"']?.*");
    }
}
