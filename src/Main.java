import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * Clase Main - Punto de entrada del programa
 * Implementa una interfaz de consola interactiva para el Árbol B+.
 * Usa BufferedReader para la lectura de datos del usuario.
 *
 * Curso: Estructuras de Datos (SOFT-10)
 * Universidad CENFOTEC - C1-2026
 */
public class Main {

    // --- LECTOR DE CONSOLA (BufferedReader) ---
    static BufferedReader lector = new BufferedReader(new InputStreamReader(System.in));

    // ============================================================
    // --- MÉTODO PRINCIPAL ---
    // ============================================================
    public static void main(String[] args) throws IOException {

        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║       ÁRBOL B+ - CENFOTEC 2026           ║");
        System.out.println("║   Estructuras de Datos | SOFT-10          ║");
        System.out.println("╚══════════════════════════════════════════╝");

        // --- CONFIGURAR EL ORDEN DEL ÁRBOL ---
        int orden = pedirOrden();
        ArbolBMas arbol = new ArbolBMas(orden);

        System.out.println("\n  ✔ Árbol B+ de orden " + orden + " creado correctamente.\n");

        // --- CICLO PRINCIPAL DEL MENÚ ---
        boolean salir = false;
        while (!salir) {
            menu();
            String opcion = lector.readLine().trim();

            System.out.println(); // Espacio visual

            switch (opcion) {
                case "1":
                    // --- INSERTAR ELEMENTO ---
                    System.out.print("  Ingrese la clave (número entero): ");
                    int claveInsertar = leerEntero();
                    System.out.print("  Ingrese el valor (texto): ");
                    String valor = lector.readLine().trim();
                    arbol.insertar(claveInsertar, valor);
                    break;

                case "2":
                    // --- BUSCAR ELEMENTO ---
                    System.out.print("  Ingrese la clave a buscar: ");
                    int claveBuscar = leerEntero();
                    String resultado = arbol.buscar(claveBuscar);
                    if (resultado != null) {
                        System.out.println("  ✔ Encontrado! Clave: " + claveBuscar + " | Valor: " + resultado);
                    } else {
                        System.out.println("  ✘ La clave " + claveBuscar + " no existe en el árbol.");
                    }
                    break;

                case "3":
                    // --- ELIMINAR ELEMENTO ---
                    System.out.print("  Ingrese la clave a eliminar: ");
                    int claveEliminar = leerEntero();
                    boolean eliminado = arbol.eliminar(claveEliminar);
                    if (eliminado) {
                        System.out.println("  ✔ Clave " + claveEliminar + " eliminada correctamente.");
                    } else {
                        System.out.println("  ✘ La clave " + claveEliminar + " no fue encontrada.");
                    }
                    break;

                case "4":
                    // --- RECORRER RANGO ---
                    System.out.print("  Ingrese la clave de inicio del rango: ");
                    int claveRango = leerEntero();
                    System.out.print("  ¿Cuántos elementos desea ver a partir de esa clave? (n): ");
                    int n = leerEntero();
                    arbol.recorrerRango(claveRango, n);
                    break;

                case "5":
                    // --- MOSTRAR ÁRBOL ---
                    arbol.mostrarArbol();
                    break;

                case "6":
                    // --- CARGAR DATOS DE PRUEBA ---
                    cargarDatosPrueba(arbol);
                    break;

                case "0":
                    // --- SALIR ---
                    salir = true;
                    System.out.println("  Gracias por usar el sistema de Árbol B+. ¡Hasta pronto!");
                    break;

                default:
                    System.out.println("  ✘ Opción no válida. Por favor ingrese un número del 0 al 6.");
            }

            System.out.println(); // Espacio visual entre operaciones
        }
    }

    // ============================================================
    // --- MÉTODO: MENÚ PRINCIPAL ---
    // ============================================================
    public static void menu() {
        System.out.println("┌─────────────────────────────────────┐");
        System.out.println("│           MENÚ PRINCIPAL            │");
        System.out.println("├─────────────────────────────────────┤");
        System.out.println("│  1. Insertar elemento               │");
        System.out.println("│  2. Buscar elemento                 │");
        System.out.println("│  3. Eliminar elemento               │");
        System.out.println("│  4. Recorrer rango                  │");
        System.out.println("│  5. Mostrar estructura del árbol    │");
        System.out.println("│  6. Cargar datos de prueba          │");
        System.out.println("│  0. Salir                           │");
        System.out.println("└─────────────────────────────────────┘");
        System.out.print("  Seleccione una opción: ");
    }

    // ============================================================
    // --- MÉTODO: PEDIR ORDEN DEL ÁRBOL ---
    // ============================================================
    private static int pedirOrden() throws IOException {
        int orden = 0;
        while (orden < 3) {
            System.out.print("\n  Ingrese el orden del árbol B+ (mínimo 3): ");
            try {
                orden = Integer.parseInt(lector.readLine().trim());
                if (orden < 3) {
                    System.out.println("  ✘ El orden debe ser al menos 3. Intente de nuevo.");
                }
            } catch (NumberFormatException e) {
                System.out.println("  ✘ Debe ingresar un número entero válido.");
            }
        }
        return orden;
    }

    // ============================================================
    // --- MÉTODO: LEER ENTERO CON VALIDACIÓN ---
    // ============================================================
    private static int leerEntero() throws IOException {
        while (true) {
            try {
                return Integer.parseInt(lector.readLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("  ✘ Ingrese un número entero válido: ");
            }
        }
    }

    // ============================================================
    // --- MÉTODO: CARGAR DATOS DE PRUEBA ---
    // Permite probar el árbol rápidamente con datos predefinidos.
    // ============================================================
    private static void cargarDatosPrueba(ArbolBMas arbol) {
        System.out.println("  Cargando datos de prueba...");

        // Insertar una serie de claves con valores de ejemplo
        int[][] datos = {
                {10}, {20}, {5}, {15}, {25}, {30}, {3}, {7}, {12}, {18}
        };
        String[] valores = {
                "Lima", "Mango", "Pera", "Uva", "Kiwi",
                "Mora", "Coco", "Fresa", "Durazno", "Papaya"
        };

        for (int i = 0; i < datos.length; i++) {
            arbol.insertar(datos[i][0], valores[i]);
        }

        System.out.println("  ✔ Se insertaron " + datos.length + " elementos de prueba.");
        System.out.println("  Use la opción 5 para ver la estructura del árbol.");
    }
}