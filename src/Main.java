import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Clase principal del sistema de reportes de ventas.
 *
 * <p>Lee los archivos generados por {@link GenerateInfoFiles} y produce dos
 * reportes en formato CSV:</p>
 * <ul>
 *   <li>{@code reporte_vendedores.csv}: vendedores ordenados de mayor a menor
 *       por dinero recaudado.</li>
 *   <li>{@code reporte_productos.csv}: productos ordenados de mayor a menor
 *       por cantidad vendida.</li>
 * </ul>
 *
 * <p>El programa detecta y reporta en consola archivos con formato erróneo,
 * IDs de producto inexistentes y cantidades negativas o cero, sin detener
 * la ejecución general.</p>
 *
 * <p><strong>Archivos de entrada requeridos en el directorio de ejecución:</strong></p>
 * <ul>
 *   <li>{@code productos.csv}: catálogo de productos.</li>
 *   <li>{@code vendedores.csv}: información de vendedores.</li>
 *   <li>{@code vendedor_<id>.csv}: uno por cada vendedor, con sus ventas.</li>
 * </ul>
 *
 * @author Yuber Sierra
 * @version 1.0
 */
class main {

    /**
     * Método principal que orquesta la lectura de archivos y la generación de reportes.
     *
     * <p>Muestra un mensaje de finalización exitosa o un mensaje de error
     * si algo sale mal durante la ejecución.</p>
     *
     * @param args argumentos de línea de comandos (no se utilizan)
     */
    public static void main(String[] args) {
        try {
            System.out.println("Iniciando procesamiento de archivos de ventas...");

            Map<String, Producto> mapaProductos = cargarProductos("productos.csv");
            Map<String, Vendedor> mapaVendedores = cargarVendedores("vendedores.csv");

            procesarArchivosDeVenta(mapaProductos, mapaVendedores);
            generarReportes(mapaVendedores, mapaProductos);

            System.out.println("¡Reportes generados exitosamente!");

        } catch (Exception e) {
            System.err.println("ERROR: " + e.getMessage());
        }
    }

    /**
     * Carga el catálogo de productos desde un archivo CSV y lo retorna
     * como un mapa indexado por ID de producto.
     *
     * <p>Formato esperado por línea:</p>
     * <pre>IDProducto;NombreProducto;PrecioPorUnidad</pre>
     *
     * <p>Las líneas con precio negativo o formato incorrecto son omitidas
     * con una advertencia en consola.</p>
     *
     * @param rutaArchivo ruta al archivo CSV de productos
     * @return mapa de productos indexado por ID
     * @throws IOException si el archivo no existe o no puede leerse
     */
    private static Map<String, Producto> cargarProductos(String rutaArchivo) throws IOException {
        return Files.lines(Paths.get(rutaArchivo))
            .filter(linea -> !linea.trim().isEmpty())
            .filter(linea -> validarLineaProducto(linea))
            .map(linea -> {
                String[] datos = linea.split(";");
                return new Producto(datos[0].trim(), datos[1].trim(), Double.parseDouble(datos[2].trim()));
            })
            .collect(Collectors.toMap(Producto::getId, p -> p));
    }

    /**
     * Valida que una línea del archivo de productos tenga el formato correcto
     * y que el precio sea positivo.
     *
     * @param linea línea de texto a validar
     * @return {@code true} si la línea es válida; {@code false} en caso contrario
     */
    private static boolean validarLineaProducto(String linea) {
        String[] datos = linea.split(";");
        if (datos.length < 3) {
            System.err.println("ADVERTENCIA - Línea de producto con formato incorrecto: " + linea);
            return false;
        }
        try {
            double precio = Double.parseDouble(datos[2].trim());
            if (precio < 0) {
                System.err.println("ADVERTENCIA - Precio negativo en producto '" + datos[0].trim() + "': " + precio);
                return false;
            }
        } catch (NumberFormatException e) {
            System.err.println("ADVERTENCIA - Precio no numérico en producto '" + datos[0].trim() + "'.");
            return false;
        }
        return true;
    }

    /**
     * Carga la información de vendedores desde un archivo CSV y la retorna
     * como un mapa indexado por número de documento.
     *
     * <p>Formato esperado por línea:</p>
     * <pre>TipoDocumento;NúmeroDocumento;Nombres;Apellidos</pre>
     *
     * <p>Las líneas con formato incorrecto son omitidas con una advertencia.</p>
     *
     * @param rutaArchivo ruta al archivo CSV de vendedores
     * @return mapa de vendedores indexado por número de documento
     * @throws IOException si el archivo no existe o no puede leerse
     */
    private static Map<String, Vendedor> cargarVendedores(String rutaArchivo) throws IOException {
        return Files.lines(Paths.get(rutaArchivo))
            .filter(linea -> !linea.trim().isEmpty())
            .filter(linea -> validarLineaVendedor(linea))
            .map(linea -> {
                String[] datos = linea.split(";");
                return new Vendedor(datos[0].trim(), datos[1].trim(), datos[2].trim(), datos[3].trim());
            })
            .collect(Collectors.toMap(Vendedor::getNumDoc, v -> v));
    }

    /**
     * Valida que una línea del archivo de vendedores tenga el formato correcto.
     *
     * @param linea línea de texto a validar
     * @return {@code true} si la línea es válida; {@code false} en caso contrario
     */
    private static boolean validarLineaVendedor(String linea) {
        String[] datos = linea.split(";");
        if (datos.length < 4) {
            System.err.println("ADVERTENCIA - Línea de vendedor con formato incorrecto: " + linea);
            return false;
        }
        return true;
    }

    /**
     * Busca y procesa todos los archivos de ventas individuales cuyo nombre
     * comienza con {@code vendedor_} y termina en {@code .csv} en el directorio actual.
     *
     * @param mapaProductos  mapa de productos cargado previamente
     * @param mapaVendedores mapa de vendedores cargado previamente
     * @throws IOException si ocurre un error al recorrer el directorio
     */
    private static void procesarArchivosDeVenta(
            Map<String, Producto> mapaProductos,
            Map<String, Vendedor> mapaVendedores) throws IOException {

        Files.walk(Paths.get("."))
            .filter(path -> path.getFileName().toString().startsWith("vendedor_")
                         && path.getFileName().toString().endsWith(".csv"))
            .forEach(path -> procesarArchivoVenta(path, mapaProductos, mapaVendedores));
    }

    /**
     * Procesa un archivo de ventas de un vendedor individual.
     *
     * <p>La primera línea identifica al vendedor (tipo y número de documento).
     * Las líneas siguientes representan cada venta con el ID del producto y la
     * cantidad vendida. Se valida que:</p>
     * <ul>
     *   <li>El vendedor exista en el archivo de información de vendedores.</li>
     *   <li>El ID de producto exista en el catálogo de productos.</li>
     *   <li>La cantidad vendida sea un número entero positivo.</li>
     * </ul>
     *
     * @param archivo        ruta al archivo de ventas del vendedor
     * @param mapaProductos  mapa de productos para validar IDs y acumular cantidades
     * @param mapaVendedores mapa de vendedores para acumular ventas totales
     */
    private static void procesarArchivoVenta(
            Path archivo,
            Map<String, Producto> mapaProductos,
            Map<String, Vendedor> mapaVendedores) {

        try {
            List<String> lineas = Files.readAllLines(archivo);

            if (lineas.isEmpty()) {
                System.err.println("ADVERTENCIA - Archivo vacío: " + archivo.getFileName());
                return;
            }

            String[] encabezado = lineas.get(0).split(";");
            if (encabezado.length < 2) {
                System.err.println("ADVERTENCIA - Encabezado inválido en: " + archivo.getFileName());
                return;
            }

            String idVendedor = encabezado[1].trim();
            Vendedor vendedor = mapaVendedores.get(idVendedor);

            if (vendedor == null) {
                System.err.println("ADVERTENCIA - Vendedor con ID '" + idVendedor
                    + "' no encontrado en vendedores.csv. Archivo: " + archivo.getFileName());
                return;
            }

            for (int i = 1; i < lineas.size(); i++) {
                String linea = lineas.get(i).trim();
                if (linea.isEmpty()) {
                    continue;
                }

                String[] datos = linea.split(";");
                if (datos.length < 2) {
                    System.err.println("ADVERTENCIA - Línea " + (i + 1)
                        + " con formato incorrecto en: " + archivo.getFileName());
                    continue;
                }

                String idProducto = datos[0].trim();
                Producto producto = mapaProductos.get(idProducto);

                if (producto == null) {
                    System.err.println("ADVERTENCIA - ID de producto '" + idProducto
                        + "' no existe en el catálogo. Línea " + (i + 1)
                        + " de: " + archivo.getFileName());
                    continue;
                }

                int cantidad;
                try {
                    cantidad = Integer.parseInt(datos[1].trim());
                } catch (NumberFormatException e) {
                    System.err.println("ADVERTENCIA - Cantidad no numérica en línea " + (i + 1)
                        + " de: " + archivo.getFileName());
                    continue;
                }

                if (cantidad <= 0) {
                    System.err.println("ADVERTENCIA - Cantidad negativa o cero en línea " + (i + 1)
                        + " de: " + archivo.getFileName());
                    continue;
                }

                vendedor.agregarVentas(producto.getPrecio() * cantidad);
                producto.agregarCantidadVendida(cantidad);
            }

        } catch (IOException e) {
            System.err.println("ERROR al leer el archivo: " + archivo.getFileName()
                + " - " + e.getMessage());
        }
    }

    /**
     * Genera los dos archivos de reporte en formato CSV.
     *
     * <p>Produce {@code reporte_vendedores.csv} con los vendedores ordenados de mayor
     * a menor por total recaudado, y {@code reporte_productos.csv} con los productos
     * ordenados de mayor a menor por cantidad vendida.</p>
     *
     * @param mapaVendedores mapa de vendedores con sus ventas totales acumuladas
     * @param mapaProductos  mapa de productos con sus cantidades vendidas acumuladas
     * @throws IOException si ocurre un error al crear o escribir los archivos de reporte
     */
    private static void generarReportes(
            Map<String, Vendedor> mapaVendedores,
            Map<String, Producto> mapaProductos) throws IOException {

        List<Vendedor> vendedoresOrdenados = mapaVendedores.values().stream()
            .sorted(Comparator.comparingDouble(Vendedor::getVentasTotales).reversed())
            .collect(Collectors.toList());

        try (PrintWriter writer = new PrintWriter("reporte_vendedores.csv", "UTF-8")) {
            for (Vendedor v : vendedoresOrdenados) {
                writer.printf("%s;%.2f%n", v.getNombreCompleto(), v.getVentasTotales());
            }
        }
        System.out.println("  -> reporte_vendedores.csv generado con "
            + vendedoresOrdenados.size() + " vendedores.");

        List<Producto> productosOrdenados = mapaProductos.values().stream()
            .sorted(Comparator.comparingInt(Producto::getCantidadVendida).reversed())
            .collect(Collectors.toList());

        try (PrintWriter writer = new PrintWriter("reporte_productos.csv", "UTF-8")) {
            for (Producto p : productosOrdenados) {
                writer.printf("%s;%.2f%n", p.getNombre(), p.getPrecio());
            }
        }
        System.out.println("  -> reporte_productos.csv generado con "
            + productosOrdenados.size() + " productos.");
    }
}
