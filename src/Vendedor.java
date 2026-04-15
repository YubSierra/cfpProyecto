/**
 * Representa un vendedor de la empresa.
 *
 * <p>Almacena los datos personales del vendedor (tipo y número de documento,
 * nombres y apellidos) y el total acumulado de dinero recaudado según los
 * archivos de ventas procesados.</p>
 *
 * @author Yuber Sierra
 * @version 1.0
 */
public class Vendedor {

    /** Tipo de documento de identidad del vendedor (CC, CE, TI, etc.). */
    private String tipoDoc;

    /** Número de documento de identidad del vendedor. */
    private String numDoc;

    /** Nombres del vendedor. */
    private String nombres;

    /** Apellidos del vendedor. */
    private String apellidos;

    /** Total de dinero recaudado por el vendedor, acumulado al procesar sus archivos de ventas. */
    private double ventasTotales;

    /**
     * Construye un nuevo Vendedor con los datos proporcionados.
     * Las ventas totales se inicializan en cero.
     *
     * @param tipoDoc   tipo de documento de identidad (ej. CC, CE, TI)
     * @param numDoc    número de documento de identidad
     * @param nombres   nombres del vendedor
     * @param apellidos apellidos del vendedor
     */
    public Vendedor(String tipoDoc, String numDoc, String nombres, String apellidos) {
        this.tipoDoc = tipoDoc;
        this.numDoc = numDoc;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.ventasTotales = 0.0;
    }

    /**
     * Retorna el número de documento de identidad del vendedor.
     *
     * @return número de documento
     */
    public String getNumDoc() {
        return numDoc;
    }

    /**
     * Retorna el nombre completo del vendedor (nombres seguidos de apellidos).
     *
     * @return nombre completo del vendedor
     */
    public String getNombreCompleto() {
        return nombres + " " + apellidos;
    }

    /**
     * Retorna el total acumulado de ventas del vendedor en pesos colombianos.
     *
     * @return total de ventas en pesos colombianos
     */
    public double getVentasTotales() {
        return ventasTotales;
    }

    /**
     * Incrementa el total de ventas del vendedor en el monto especificado.
     *
     * @param monto valor monetario adicional a acumular; debe ser mayor que cero
     */
    public void agregarVentas(double monto) {
        this.ventasTotales += monto;
    }
}
