import java.io.PrintWriter;
import java.util.Random;

/**
 * Clase generadora de archivos de prueba para el sistema de ventas.
 *
 * <p>Al ejecutarse, genera tres tipos de archivos planos en formato CSV que
 * sirven como entrada para la clase {@code main}:</p>
 * <ul>
 *   <li>{@code productos.csv}: catálogo con información de productos.</li>
 *   <li>{@code vendedores.csv}: información personal de los vendedores.</li>
 *   <li>{@code vendedor_<id>.csv}: un archivo de ventas por cada vendedor generado.</li>
 * </ul>
 *
 * <p>Ninguno de los métodos solicita información al usuario; toda la
 * información es generada de manera pseudoaleatoria a partir de listas
 * internas de nombres y precios reales.</p>
 *
 * @author Yuber Sierra
 * @version 1.0
 */
public class GenerateInfoFiles {

    /** Lista de nombres de pila utilizados para generar vendedores de forma pseudoaleatoria. */
    private static final String[] NOMBRES = {
        "Carlos", "Ana", "Luis", "Maria", "Juan",
        "Pedro", "Laura", "Jorge", "Sandra", "Andres"
    };

    /** Lista de apellidos utilizados para generar vendedores de forma pseudoaleatoria. */
    private static final String[] APELLIDOS = {
        "Gomez", "Perez", "Rodriguez", "Martinez",
        "Lopez", "Garcia", "Hernandez", "Torres"
    };

    /** Tipos de documento de identidad válidos manejados por el sistema. */
    private static final String[] TIPOS_DOC = {"CC", "CE", "TI"};

    /** Nombres de los productos disponibles en el catálogo de prueba. */
    private static final String[] PRODUCTOS_NOMBRES = {
        "Laptop", "Mouse", "Teclado", "Monitor",
        "Auriculares", "Webcam", "Impresora", "Disco Duro"
    };

    /**
     * Precios unitarios de los productos en pesos colombianos,
     * en el mismo orden que {@link #PRODUCTOS_NOMBRES}.
     */
    private static final double[] PRODUCTOS_PRECIOS = {
        2500000.50, 80000.00, 150000.99, 950000.00,
        200000.00, 180000.00, 750000.00, 320000.00
    };

    /**
     * Método principal que inicia la generación de todos los archivos de prueba.
     *
     * <p>Genera el archivo de productos, el archivo de información de vendedores y,
     * por cada vendedor creado, su archivo individual de ventas.
     * Muestra un mensaje de finalización exitosa o un mensaje de error si algo falla.</p>
     *
     * @param args argumentos de línea de comandos (no se utilizan)
     */
    public static void main(String[] args) {
        try {
            System.out.println("Iniciando generación de archivos de prueba...");

            createProductsFile(PRODUCTOS_NOMBRES.length);
            createSalesManInfoFile(5);

            System.out.println("¡Archivos generados exitosamente!");

        } catch (Exception e) {
            System.err.println("ERROR al generar archivos: " + e.getMessage());
        }
    }

    /**
     * Crea el archivo CSV con información pseudoaleatoria de productos.
     *
     * <p>El archivo generado se llama {@code productos.csv} y sigue el formato:</p>
     * <pre>IDProducto;NombreProducto;PrecioPorUnidad</pre>
     *
     * @param productsCount número de productos a incluir; no debe superar el tamaño
     *                      de las listas internas {@link #PRODUCTOS_NOMBRES} y
     *                      {@link #PRODUCTOS_PRECIOS}
     * @throws Exception si ocurre un error al crear o escribir el archivo
     */
    public static void createProductsFile(int productsCount) throws Exception {
        try (PrintWriter writer = new PrintWriter("productos.csv", "UTF-8")) {
            for (int i = 0; i < productsCount; i++) {
                writer.println((i + 1) + ";" + PRODUCTOS_NOMBRES[i] + ";" + PRODUCTOS_PRECIOS[i]);
            }
        }
        System.out.println("  -> productos.csv generado con " + productsCount + " productos.");
    }

    /**
     * Crea el archivo CSV con información pseudoaleatoria de vendedores.
     *
     * <p>El archivo generado se llama {@code vendedores.csv} y sigue el formato:</p>
     * <pre>TipoDocumento;NúmeroDocumento;Nombres;Apellidos</pre>
     *
     * <p>Por cada vendedor generado se invoca {@link #createSalesMenFile} para
     * crear su archivo individual de ventas.</p>
     *
     * @param salesmanCount número de vendedores a generar; debe ser mayor que cero
     * @throws Exception si ocurre un error al crear o escribir los archivos
     */
    public static void createSalesManInfoFile(int salesmanCount) throws Exception {
        Random rand = new Random();

        try (PrintWriter writer = new PrintWriter("vendedores.csv", "UTF-8")) {
            for (int i = 0; i < salesmanCount; i++) {
                long id = 100000000L + rand.nextInt(900000000);
                String nombre = NOMBRES[rand.nextInt(NOMBRES.length)];
                String apellido = APELLIDOS[rand.nextInt(APELLIDOS.length)];
                String tipoDoc = TIPOS_DOC[rand.nextInt(TIPOS_DOC.length)];

                writer.println(tipoDoc + ";" + id + ";" + nombre + ";" + apellido);

                createSalesMenFile(rand.nextInt(4) + 2, nombre, id);
            }
        }
        System.out.println("  -> vendedores.csv generado con " + salesmanCount + " vendedores.");
    }

    /**
     * Crea el archivo CSV de ventas de un vendedor específico.
     *
     * <p>El archivo se nombra {@code vendedor_<id>.csv} y sigue el formato:</p>
     * <pre>
     * TipoDocVendedor;NúmeroDocVendedor
     * IDProducto1;CantidadProducto1Vendido;
     * IDProducto2;CantidadProducto2Vendido;
     * </pre>
     *
     * <p>La primera línea identifica al vendedor; cada línea siguiente representa
     * una venta con el ID del producto y la cantidad vendida generados aleatoriamente.</p>
     *
     * @param randomSalesCount número de líneas de venta a generar; debe ser mayor que cero
     * @param name             nombre del vendedor, usado para el mensaje de log en consola
     * @param id               número de documento del vendedor, usado como nombre del archivo
     * @throws Exception si ocurre un error al crear o escribir el archivo
     */
    public static void createSalesMenFile(int randomSalesCount, String name, long id) throws Exception {
        Random rand = new Random();
        String fileName = "vendedor_" + id + ".csv";

        try (PrintWriter writer = new PrintWriter(fileName, "UTF-8")) {
            writer.println(TIPOS_DOC[rand.nextInt(TIPOS_DOC.length)] + ";" + id);

            for (int i = 0; i < randomSalesCount; i++) {
                int idProducto = rand.nextInt(PRODUCTOS_NOMBRES.length) + 1;
                int cantidad = rand.nextInt(10) + 1;
                writer.println(idProducto + ";" + cantidad + ";");
            }
        }
        System.out.println("  -> " + fileName + " generado para vendedor: " + name + ".");
    }
}
