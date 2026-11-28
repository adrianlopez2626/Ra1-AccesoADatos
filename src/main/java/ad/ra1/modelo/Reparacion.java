package ad.ra1.modelo;

import java.math.BigDecimal;

public record Reparacion(
        int id,
        String matricula,
        String servicio,
        BigDecimal coste,
        int horasManoObra
) {
    public Reparacion {
        if (id <= 0) throw new IllegalArgumentException("El ID debe ser positivo");
        if (matricula == null || matricula.isBlank()) throw new IllegalArgumentException("La matrícula es obligatoria");
        if (servicio == null || servicio.isBlank()) throw new IllegalArgumentException("El servicio es obligatorio");
        if (coste == null || coste.compareTo(BigDecimal.ZERO) < 0) throw new IllegalArgumentException("El coste no puede ser negativo");
        if (horasManoObra < 0) throw new IllegalArgumentException("Las horas no pueden ser negativas");
    }
}