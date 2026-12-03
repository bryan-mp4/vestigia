package co.edu.uts.vestigia.config;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class GeneradorImagenPlaceholder {

    private GeneradorImagenPlaceholder() {
    }

    public static void escribir(Path destino, String categoria, String tipoMime) throws IOException {
        String formato = switch (tipoMime) {
            case "image/png" -> "png";
            case "image/jpeg" -> "jpeg";
            default -> throw new IllegalArgumentException("Tipo MIME no admitido para un placeholder: " + tipoMime);
        };
        Files.createDirectories(destino.getParent());
        if (!ImageIO.write(crearImagen(categoria), formato, destino.toFile())) {
            throw new IOException("No hay un escritor de imagen disponible para el formato " + formato + ".");
        }
    }

    private static BufferedImage crearImagen(String categoria) {
        int ancho = 1200;
        int alto = 900;
        BufferedImage imagen = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = imagen.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            Color inicio = new Color(0x1F, 0x2A, 0x44);
            Color fin = new Color(0x14, 0x1C, 0x30);
            g.setPaint(new GradientPaint(0, 0, inicio, ancho, alto, fin));
            g.fillRect(0, 0, ancho, alto);

            g.setColor(new Color(0xB0, 0x8D, 0x57));
            g.setStroke(new BasicStroke(8f));
            g.drawRect(24, 24, ancho - 48, alto - 48);
            g.setStroke(new BasicStroke(2f));
            g.drawRect(48, 48, ancho - 96, alto - 96);

            String inicial = categoria.substring(0, 1).toUpperCase();
            g.setFont(new Font("Serif", Font.BOLD, 320));
            FontMetrics fm = g.getFontMetrics();
            int x = (ancho - fm.stringWidth(inicial)) / 2;
            int y = (alto + fm.getAscent()) / 2 - 60;
            g.setColor(new Color(0xB0, 0x8D, 0x57, 90));
            g.drawString(inicial, x, y);

            g.setFont(new Font("Serif", Font.BOLD, 48));
            g.setColor(new Color(0xF7, 0xF3, 0xEA));
            String texto = "VESTIGIA \u00b7 " + categoria.toUpperCase();
            FontMetrics fm2 = g.getFontMetrics();
            int x2 = (ancho - fm2.stringWidth(texto)) / 2;
            g.drawString(texto, x2, alto - 120);
        } finally {
            g.dispose();
        }
        return imagen;
    }
}
