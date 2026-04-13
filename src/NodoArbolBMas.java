import java.util.ArrayList;
import java.util.List;

/**
 * Clase NodoArbolBMas
 * Representa un nodo dentro del Árbol B+.
 * Puede ser un nodo hoja (contiene datos) o un nodo interno (contiene solo claves).
 */
public class NodoArbolBMas {

    // --- ATRIBUTOS DEL NODO ---
    List<Integer> listaClaves;      // Claves almacenadas en el nodo
    List<String> listaValores;      // Valores (solo usados en hojas)
    List<NodoArbolBMas> listaHijos; // Hijos del nodo (vacía si es hoja)
    boolean esHoja;                 // Indica si el nodo es una hoja
    NodoArbolBMas siguiente;        // Referencia a la siguiente hoja (null si es nodo interno)

    // --- CONSTRUCTOR ---
    public NodoArbolBMas(boolean esHoja) {
        this.esHoja = esHoja;
        this.listaClaves = new ArrayList<>();
        this.listaValores = new ArrayList<>();
        this.listaHijos = new ArrayList<>();
        this.siguiente = null; // Solo se usa en hojas; en nodos internos siempre es null
    }
}