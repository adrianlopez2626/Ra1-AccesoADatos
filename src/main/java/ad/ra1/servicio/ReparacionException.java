package ad.ra1.servicio;

/** Excepción específica de la lógica y validación del taller mecánico. */
public class ReparacionException extends Exception {

    private final String codigo;

    public ReparacionException(String codigo, String mensaje) {
        super(mensaje);
        this.codigo = codigo;
    }

    public ReparacionException(String codigo, String mensaje, Throwable causa) {
        super(mensaje, causa);
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }
}