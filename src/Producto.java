/**
 * Representa un producto del catálogo de la empresa.
 *
 * <p>Almacena el identificador, nombre y precio unitario del producto,
 * así como la cantidad total de unidades vendidas acumulada durante
 * el procesamiento de los archivos de ventas.</p>
 *
 * @author Yuber Sierra
 * @version 1.0
 */
public class Producto {

    /** Identificador único del producto (corresponde al IDProducto del archivo CSV). */
    private String id;

    /** Nombre descriptivo del producto. */
    private String nombre;

    /** Precio unitario del producto en pesos colombianos. */
    private double precio;

    /** Cantidad total de unidades vendidas, acumulada al procesar los archivos de ventas. */
    private int cantidadVendida;

    /**
     * Construye un nuevo Producto con los datos proporcionados.
     * La cantidad vendida se inicializa en cero.
     *
     * @param id     identificador único del producto
     * @param nombre nombre descriptivo del producto
     * @param precio precio unitario en pesos colombianos; debe ser mayor que cero
     */
    public Producto(String id, String nombre, double precio) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.cantidadVendida = 0;
    }

    /**
     * Retorna el identificador único del producto.
     *
     * @return identificador del producto
     */
    public String getId() {
        return id;
    }

    /**
     * Retorna el nombre del producto.
     *
     * @return nombre del producto
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Retorna el precio unitario del producto.
     *
     * @return precio unitario en pesos colombianos
     */
    public double getPrecio() {
        return precio;
    }

    /**
     * Retorna la cantidad total de unidades vendidas acumulada.
     *
     * @return cantidad total de unidades vendidas
     */
    public int getCantidadVendida() {
        return cantidadVendida;
    }

    /**
     * Incrementa la cantidad vendida en el valor especificado.
     *
     * @param cantidad número de unidades adicionales vendidas; debe ser mayor que cero
     */
    public void agregarCantidadVendida(int cantidad) {
        this.cantidadVendida += cantidad;
    }
}
