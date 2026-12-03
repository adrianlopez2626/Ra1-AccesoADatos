package ad.ra1.ficheros;

import ad.ra1.modelo.Reparacion;

import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class AccesoFicheros {

    private static final int LONG_TEXTO = 20;
    // Registro fijo de 96 bytes: int(4) + 20 chars*2(40) + 20 chars*2(40) + double(8) + int(4)
    public static final int TAM_REGISTRO = 4 + (LONG_TEXTO * 2) + (LONG_TEXTO * 2) + 8 + 4;
    private static final int OFFSET_HORAS = 92;

    /** Lectura secuencial de CSV en UTF-8 hacia objetos Reparacion. */
    public List<Reparacion> leerCsv(Path fichero) throws IOException {
        List<Reparacion> lista = new ArrayList<>();
        try (BufferedReader lector = Files.newBufferedReader(fichero, StandardCharsets.UTF_8)) {
            lector.readLine(); // Omite la línea de cabecera
            String linea;
            while ((linea = lector.readLine()) != null) {
                if (linea.isBlank()) continue;
                String[] partes = linea.split(";");
                lista.add(new Reparacion(
                        Integer.parseInt(partes[0].trim()),
                        partes[1].trim(),
                        partes[2].trim(),
                        new BigDecimal(partes[3].trim()),
                        Integer.parseInt(partes[4].trim())
                ));
            }
        }
        return lista;
    }

    /** Escritura secuencial binaria con registros de tamaño fijo. */
    public void escribirBinario(Path fichero, List<Reparacion> reparaciones) throws IOException {
        try (DataOutputStream salida = new DataOutputStream(
                new BufferedOutputStream(Files.newOutputStream(fichero)))) {
            for (Reparacion r : reparaciones) {
                salida.writeInt(r.id());
                escribirTextoFijo(salida, r.matricula());
                escribirTextoFijo(salida, r.servicio());
                salida.writeDouble(r.coste().doubleValue());
                salida.writeInt(r.horasManoObra());
            }
        }
    }

    /** Lectura directa por posición (acceso aleatorio). */
    public Reparacion leerRegistro(Path fichero, int indice) throws IOException {
        try (RandomAccessFile raf = new RandomAccessFile(fichero.toFile(), "r")) {
            comprobarIndice(raf, indice);
            raf.seek((long) indice * TAM_REGISTRO);
            int id = raf.readInt();
            String matricula = leerTextoFijo(raf);
            String servicio = leerTextoFijo(raf);
            BigDecimal coste = BigDecimal.valueOf(raf.readDouble());
            int horas = raf.readInt();
            return new Reparacion(id, matricula, servicio, coste, horas);
        }
    }

    /** Modifica solo el campo horas del registro indicado sin reescribir el archivo. */
    public void actualizarHoras(Path fichero, int indice, int nuevasHoras) throws IOException {
        if (nuevasHoras < 0) throw new IllegalArgumentException("Las horas no pueden ser negativas");
        try (RandomAccessFile raf = new RandomAccessFile(fichero.toFile(), "rw")) {
            comprobarIndice(raf, indice);
            raf.seek((long) indice * TAM_REGISTRO + OFFSET_HORAS);
            raf.writeInt(nuevasHoras);
        }
    }

    private void escribirTextoFijo(DataOutput salida, String texto) throws IOException {
        String ajustado = String.format("%-" + LONG_TEXTO + "s", texto);
        if (ajustado.length() > LONG_TEXTO) {
            ajustado = ajustado.substring(0, LONG_TEXTO);
        }
        salida.writeChars(ajustado);
    }

    private String leerTextoFijo(DataInput entrada) throws IOException {
        char[] chars = new char[LONG_TEXTO];
        for (int i = 0; i < LONG_TEXTO; i++) {
            chars[i] = entrada.readChar();
        }
        return new String(chars).trim();
    }

    private void comprobarIndice(RandomAccessFile raf, int indice) throws IOException {
        long numRegistros = raf.length() / TAM_REGISTRO;
        if (indice < 0 || indice >= numRegistros) {
            throw new IndexOutOfBoundsException("Índice fuera de rango: " + indice);
        }
    }
}