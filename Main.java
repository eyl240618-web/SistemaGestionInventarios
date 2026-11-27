import java.util.ArrayList;
import java.util.Scanner;

// Interfaz que define operaciones comunes para administrar existencias.
interface Gestionable {
    void agregarStock(int cantidad);
    boolean retirarStock(int cantidad);
}

// Clase abstracta que contiene atributos y comportamientos comunes.
abstract class Producto implements Gestionable {
    protected int id;
    protected String nombre;
    protected double precio;
    protected int stock;

    public Producto(int id, String nombre, double precio, int stock) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.stock = stock;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public double getPrecio() { return precio; }
    public int getStock() { return stock; }

    // Cada subclase define su propia descripción.
    public abstract String obtenerTipo();
    public abstract String obtenerDetalle();

    // Método común que se utiliza de forma polimórfica.
    public void mostrarInformacion() {
        System.out.println("ID: " + id + " | " + nombre
                + " | Tipo: " + obtenerTipo()
                + " | Precio: $" + String.format("%.2f", precio)
                + " | Stock: " + stock
                + " | " + obtenerDetalle());
    }

    public double calcularValorInventario() {
        return precio * stock;
    }

    @Override
    public void agregarStock(int cantidad) {
        if (cantidad > 0) {
            stock += cantidad;
            System.out.println("Existencias agregadas correctamente.");
        } else {
            System.out.println("La cantidad debe ser mayor a cero.");
        }
    }

    @Override
    public boolean retirarStock(int cantidad) {
        if (cantidad > 0 && cantidad <= stock) {
            stock -= cantidad;
            return true;
        }
        return false;
    }
}

// Subclase para productos electrónicos.
class Electronico extends Producto {
    private int mesesGarantia;

    public Electronico(int id, String nombre, double precio, int stock,
                       int mesesGarantia) {
        super(id, nombre, precio, stock);
        this.mesesGarantia = mesesGarantia;
    }

    @Override
    public String obtenerTipo() { return "Electrónico"; }

    @Override
    public String obtenerDetalle() {
        return "Garantía: " + mesesGarantia + " meses";
    }
}

// Subclase para alimentos.
class Alimento extends Producto {
    private String fechaCaducidad;

    public Alimento(int id, String nombre, double precio, int stock,
                   String fechaCaducidad) {
        super(id, nombre, precio, stock);
        this.fechaCaducidad = fechaCaducidad;
    }

    @Override
    public String obtenerTipo() { return "Alimento"; }

    @Override
    public String obtenerDetalle() {
        return "Caducidad: " + fechaCaducidad;
    }
}

// Subclase para ropa.
class Ropa extends Producto {
    private String talla;

    public Ropa(int id, String nombre, double precio, int stock, String talla) {
        super(id, nombre, precio, stock);
        this.talla = talla;
    }

    @Override
    public String obtenerTipo() { return "Ropa"; }

    @Override
    public String obtenerDetalle() {
        return "Talla: " + talla;
    }
}

// Clase principal: administra el inventario mediante una lista de Producto.
public class Main {
    private static ArrayList<Producto> inventario = new ArrayList<>();
    private static Scanner entrada = new Scanner(System.in);

    public static void main(String[] args) {
        // Productos iniciales para probar el sistema.
        inventario.add(new Electronico(1, "Audífonos", 450.00, 8, 12));
        inventario.add(new Alimento(2, "Cereal", 65.50, 20, "15/12/2026"));
        inventario.add(new Ropa(3, "Playera", 180.00, 12, "M"));

        int opcion;
        do {
            System.out.println("\n===== SISTEMA DE GESTIÓN DE INVENTARIOS =====");
            System.out.println("1. Mostrar inventario");
            System.out.println("2. Agregar existencias");
            System.out.println("3. Registrar venta");
            System.out.println("4. Calcular valor total del inventario");
            System.out.println("5. Salir");
            System.out.print("Selecciona una opción: ");

            opcion = leerEntero();

            switch (opcion) {
                case 1:
                    mostrarInventario();
                    break;
                case 2:
                    agregarExistencias();
                    break;
                case 3:
                    registrarVenta();
                    break;
                case 4:
                    calcularTotal();
                    break;
                case 5:
                    System.out.println("Gracias por utilizar el sistema.");
                    break;
                default:
                    System.out.println("Opción no válida. Intenta nuevamente.");
            }
        } while (opcion != 5);
    }

    private static int leerEntero() {
        while (!entrada.hasNextInt()) {
            System.out.print("Ingresa un número válido: ");
            entrada.next();
        }
        int valor = entrada.nextInt();
        entrada.nextLine();
        return valor;
    }

    private static Producto buscarProducto(int id) {
        for (Producto producto : inventario) {
            if (producto.getId() == id) {
                return producto;
            }
        }
        return null;
    }

    private static void mostrarInventario() {
        System.out.println("\n--- INVENTARIO ---");
        if (inventario.isEmpty()) {
            System.out.println("No hay productos registrados.");
            return;
        }

        // Polimorfismo: cada objeto ejecuta su propia versión de los métodos.
        for (Producto producto : inventario) {
            producto.mostrarInformacion();
        }
    }

    private static void agregarExistencias() {
        mostrarInventario();
        System.out.print("Escribe el ID del producto: ");
        int id = leerEntero();
        Producto producto = buscarProducto(id);

        if (producto == null) {
            System.out.println("Producto no encontrado.");
            return;
        }

        System.out.print("Cantidad que deseas agregar: ");
        int cantidad = leerEntero();
        producto.agregarStock(cantidad);
        System.out.println("Stock actual: " + producto.getStock());
    }

    private static void registrarVenta() {
        mostrarInventario();
        System.out.print("Escribe el ID del producto vendido: ");
        int id = leerEntero();
        Producto producto = buscarProducto(id);

        if (producto == null) {
            System.out.println("Producto no encontrado.");
            return;
        }

        System.out.print("Cantidad a vender: ");
        int cantidad = leerEntero();

        if (producto.retirarStock(cantidad)) {
            double totalVenta = producto.getPrecio() * cantidad;
            System.out.println("Venta registrada correctamente.");
            System.out.println("Total de la venta: $" + String.format("%.2f", totalVenta));
            System.out.println("Existencias restantes: " + producto.getStock());
        } else {
            System.out.println("No se pudo realizar la venta. "
                    + "Verifica la cantidad y las existencias.");
        }
    }

    private static void calcularTotal() {
        double total = 0;

        // La misma operación funciona con productos de distintas subclases.
        for (Producto producto : inventario) {
            total += producto.calcularValorInventario();
        }

        System.out.println("Valor total del inventario: $"
                + String.format("%.2f", total));
    }
}
