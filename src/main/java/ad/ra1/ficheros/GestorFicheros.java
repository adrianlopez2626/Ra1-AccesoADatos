package ad.ra1.ficheros;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.List;
import java.util.stream.Stream;

public class GestorFicheros {

    public Path crearDirectorio(Path directorio) throws IOException {
        return Files.createDirectories(directorio);
    }

    public Path copiar(Path origen, Path destino, boolean sobrescribir) throws IOException {
        if (sobrescribir) {
            return Files.copy(origen, destino, StandardCopyOption.REPLACE_EXISTING);
        }
        return Files.copy(origen, destino);
    }

    public Path mover(Path origen, Path destino, boolean sobrescribir) throws IOException {
        if (sobrescribir) {
            return Files.move(origen, destino, StandardCopyOption.REPLACE_EXISTING);
        }
        return Files.move(origen, destino);
    }

    public List<Path> listar(Path directorio) throws IOException {
        // Se cierra el Stream con try-with-resources para liberar el descriptor de directorio
        try (Stream<Path> flujo = Files.list(directorio)) {
            return flujo.sorted().toList();
        }
    }

    public List<Path> buscarRecursivo(Path directorio, String patronGlob) throws IOException {
        PathMatcher comparador = FileSystems.getDefault().getPathMatcher("glob:" + patronGlob);
        try (Stream<Path> flujo = Files.walk(directorio)) {
            return flujo.filter(Files::isRegularFile)
                    .filter(p -> comparador.matches(p.getFileName()))
                    .sorted()
                    .toList();
        }
    }

    public String describir(Path fichero) throws IOException {
        BasicFileAttributes attrs = Files.readAttributes(fichero, BasicFileAttributes.class);
        return String.format("Nombre: %s | Tamaño: %d bytes | Modificado: %s | Legible: %b | Escribible: %b",
                fichero.getFileName(),
                attrs.size(),
                attrs.lastModifiedTime(),
                Files.isReadable(fichero),
                Files.isWritable(fichero));
    }

    /** Impide rutas que salgan del directorio base (path traversal). */
    public Path resolverSeguro(Path base, String relativa) {
        Path baseNormal = base.toAbsolutePath().normalize();
        Path resultado = baseNormal.resolve(relativa).normalize();
        if (!resultado.startsWith(baseNormal)) {
            throw new IllegalArgumentException("La ruta <<" + relativa + ">> se sale del directorio permitido");
        }
        return resultado;
    }

    public boolean eliminar(Path ruta) throws IOException {
        return Files.deleteIfExists(ruta);
    }

    /** Borra un directorio y todo su contenido (primero ficheros, luego carpetas). */
    public void eliminarRecursivo(Path raiz) throws IOException {
        if (!Files.exists(raiz)) return;
        Files.walkFileTree(raiz, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                Files.delete(file);
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
                if (exc != null) throw exc;
                Files.delete(dir);
                return FileVisitResult.CONTINUE;
            }
        });
    }

    /** Crea un fichero temporal en la misma carpeta que el destino. */
    public Path crearTemporalJuntoA(Path destino) throws IOException {
        Path padre = destino.toAbsolutePath().getParent();
        if (padre != null) {
            Files.createDirectories(padre);
        }
        return Files.createTempFile(padre, "tmp_", ".tmp");
    }

    /** Sustituye el destino por el temporal (intentando movimiento atómico). */
    public void reemplazar(Path temporal, Path destino) throws IOException {
        try {
            Files.move(temporal, destino, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temporal, destino, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}