package tienda.util;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Utilidad para escribir logs del sistema en archivo de texto.
 * Unidad 2 - Archivos de texto (Tema 5)
 */
public class LogUtil {
    private static final String ARCHIVO_LOG = "log_sistema.txt";

    public static void log(String nivel, String mensaje) {
        String timestamp = LocalDateTime.now()
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String linea = "[" + timestamp + "] [" + nivel + "] " + mensaje;

        // Imprimir en consola
        System.out.println(linea);

        // Escribir en archivo (modo append)
        try (PrintWriter pw = new PrintWriter(new FileWriter(ARCHIVO_LOG, true))) {
            pw.println(linea);
        } catch (IOException e) {
            System.err.println("Error escribiendo log: " + e.getMessage());
        }
    }

    public static void info(String mensaje) { log("INFO", mensaje); }
    public static void error(String mensaje) { log("ERROR", mensaje); }
    public static void advertencia(String mensaje) { log("ADVERTENCIA", mensaje); }
}
