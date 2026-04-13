import java.util.ArrayList;
import java.util.List;

/**
 * Clase ArbolBMas
 * Implementa un Árbol B+ con auto-balanceo.
 * Cada nodo puede tener entre orden/2 y orden hijos.
 * Todos los datos se almacenan en las hojas, enlazadas entre sí.
 */
public class ArbolBMas {

    // --- ATRIBUTOS DEL ÁRBOL ---
    private NodoArbolBMas raiz;
    private int orden; // Número máximo de hijos por nodo

    // --- CONSTRUCTOR ---
    public ArbolBMas(int orden) {
        this.orden = orden;
        this.raiz = new NodoArbolBMas(true); // El árbol comienza con una hoja vacía como raíz
    }

    // ============================================================
    // --- MÉTODO: INSERTAR ---
    // Inserta un elemento con su clave y valor en el árbol.
    // Si se produce desbordamiento, se divide y rebalancea.
    // ============================================================
    public void insertar(int clave, String valor) {
        NodoArbolBMas nodoRaiz = raiz;

        // Si la raíz está llena, hay que dividirla antes de insertar
        if (nodoRaiz.listaClaves.size() == orden - 1) {
            NodoArbolBMas nuevaRaiz = new NodoArbolBMas(false);
            nuevaRaiz.listaHijos.add(raiz);
            dividirHijo(nuevaRaiz, 0, raiz);
            raiz = nuevaRaiz;
        }

        insertarNoLleno(raiz, clave, valor);
        System.out.println("  ✔ Elemento con clave " + clave + " insertado correctamente.");
    }

    /**
     * Inserta en un nodo que se garantiza que no está lleno.
     */
    private void insertarNoLleno(NodoArbolBMas nodo, int clave, String valor) {
        int i = nodo.listaClaves.size() - 1;

        if (nodo.esHoja) {
            // Insertar la clave en la posición correcta (orden ascendente)
            nodo.listaClaves.add(0);
            nodo.listaValores.add(null);

            while (i >= 0 && clave < nodo.listaClaves.get(i)) {
                nodo.listaClaves.set(i + 1, nodo.listaClaves.get(i));
                nodo.listaValores.set(i + 1, nodo.listaValores.get(i));
                i--;
            }
            nodo.listaClaves.set(i + 1, clave);
            nodo.listaValores.set(i + 1, valor);

            // Dividir la hoja si alcanzó el límite permitido
            if (nodo.listaClaves.size() == orden - 1) {
                // La división la maneja el llamador si es necesario
            }

        } else {
            // Encontrar el hijo correcto donde insertar
            while (i >= 0 && clave < nodo.listaClaves.get(i)) {
                i--;
            }
            i++;

            NodoArbolBMas hijo = nodo.listaHijos.get(i);

            // Si el hijo está lleno, dividirlo primero
            if (hijo.listaClaves.size() == orden - 1) {
                dividirHijo(nodo, i, hijo);
                if (clave >= nodo.listaClaves.get(i)) {
                    i++;
                }
            }

            insertarNoLleno(nodo.listaHijos.get(i), clave, valor);
        }
    }

    // ============================================================
    // --- MÉTODO: DIVIDIR HIJO ---
    // Se invoca cuando un nodo ha alcanzado la cantidad máxima de claves.
    // Divide el nodo hijo en dos y sube la clave mediana al padre.
    // ============================================================
    public void dividirHijo(NodoArbolBMas padre, int indice, NodoArbolBMas hijo) {
        int mitad = (orden - 1) / 2;
        NodoArbolBMas nuevoNodo = new NodoArbolBMas(hijo.esHoja);

        if (hijo.esHoja) {
            // --- División de hoja ---
            // El nuevo nodo toma la mitad derecha de las claves y valores
            for (int j = mitad; j < hijo.listaClaves.size(); j++) {
                nuevoNodo.listaClaves.add(hijo.listaClaves.get(j));
                nuevoNodo.listaValores.add(hijo.listaValores.get(j));
            }

            // Eliminar las claves que se pasaron al nuevo nodo
            List<Integer> clavesRestantes = new ArrayList<>(hijo.listaClaves.subList(0, mitad));
            List<String> valoresRestantes = new ArrayList<>(hijo.listaValores.subList(0, mitad));
            hijo.listaClaves = clavesRestantes;
            hijo.listaValores = valoresRestantes;

            // Enlazar las hojas (lista enlazada de hojas)
            nuevoNodo.siguiente = hijo.siguiente;
            hijo.siguiente = nuevoNodo;

            // Subir la primera clave del nuevo nodo al padre
            padre.listaClaves.add(indice, nuevoNodo.listaClaves.get(0));

        } else {
            // --- División de nodo interno ---
            int claveSube = hijo.listaClaves.get(mitad);

            for (int j = mitad + 1; j < hijo.listaClaves.size(); j++) {
                nuevoNodo.listaClaves.add(hijo.listaClaves.get(j));
            }
            for (int j = mitad + 1; j < hijo.listaHijos.size(); j++) {
                nuevoNodo.listaHijos.add(hijo.listaHijos.get(j));
            }

            List<Integer> clavesRestantes = new ArrayList<>(hijo.listaClaves.subList(0, mitad));
            List<NodoArbolBMas> hijosRestantes = new ArrayList<>(hijo.listaHijos.subList(0, mitad + 1));
            hijo.listaClaves = clavesRestantes;
            hijo.listaHijos = hijosRestantes;

            padre.listaClaves.add(indice, claveSube);
        }

        // Agregar el nuevo nodo como hijo del padre
        padre.listaHijos.add(indice + 1, nuevoNodo);
    }

    // ============================================================
    // --- MÉTODO: BUSCAR ---
    // Busca un elemento por clave. Retorna su valor si lo encuentra.
    // ============================================================
    public String buscar(int clave) {
        return buscarEnNodo(raiz, clave);
    }

    private String buscarEnNodo(NodoArbolBMas nodo, int clave) {
        int i = 0;

        // Avanzar hasta encontrar la posición correcta
        while (i < nodo.listaClaves.size() && clave > nodo.listaClaves.get(i)) {
            i++;
        }

        if (nodo.esHoja) {
            // Buscar en la hoja directamente
            if (i < nodo.listaClaves.size() && nodo.listaClaves.get(i) == clave) {
                return nodo.listaValores.get(i);
            }
            return null; // No encontrado
        }

        // Navegar hacia el hijo correspondiente
        if (i < nodo.listaClaves.size() && nodo.listaClaves.get(i) == clave) {
            i++; // En nodos internos, igual ir al hijo derecho
        }
        return buscarEnNodo(nodo.listaHijos.get(i), clave);
    }

    // ============================================================
    // --- MÉTODO: ELIMINAR ---
    // Elimina un elemento por su clave del árbol.
    // Rebalancea si la eliminación deja al nodo con pocas claves.
    // ============================================================
    public boolean eliminar(int clave) {
        boolean eliminado = eliminarDeNodo(raiz, clave, null, -1);

        // Si la raíz queda vacía y tiene un hijo, ese hijo se convierte en la nueva raíz
        if (!raiz.esHoja && raiz.listaClaves.isEmpty()) {
            raiz = raiz.listaHijos.get(0);
        }

        return eliminado;
    }

    private boolean eliminarDeNodo(NodoArbolBMas nodo, int clave, NodoArbolBMas padre, int indicePadre) {
        int i = 0;

        // Buscar la posición de la clave
        while (i < nodo.listaClaves.size() && clave > nodo.listaClaves.get(i)) {
            i++;
        }

        if (nodo.esHoja) {
            // --- Eliminación en hoja ---
            if (i < nodo.listaClaves.size() && nodo.listaClaves.get(i) == clave) {
                nodo.listaClaves.remove(i);
                nodo.listaValores.remove(i);

                // Actualizar la clave en el padre si es necesario
                if (padre != null && !nodo.listaClaves.isEmpty()) {
                    actualizarClavePadre(raiz, clave, nodo.listaClaves.get(0));
                }

                // Rebalancear si la hoja quedó con pocas claves
                if (padre != null) {
                    rebalancear(padre, indicePadre);
                }

                return true;
            }
            return false; // Clave no encontrada

        } else {
            // --- Navegación hacia el hijo correcto ---
            if (i < nodo.listaClaves.size() && nodo.listaClaves.get(i) == clave) {
                i++; // Ir al hijo derecho en nodos internos
            }
            return eliminarDeNodo(nodo.listaHijos.get(i), clave, nodo, i);
        }
    }

    /**
     * Actualiza en los nodos internos la referencia a una clave que fue eliminada.
     */
    private void actualizarClavePadre(NodoArbolBMas nodo, int claveVieja, int claveNueva) {
        if (nodo.esHoja) return;

        for (int i = 0; i < nodo.listaClaves.size(); i++) {
            if (nodo.listaClaves.get(i) == claveVieja) {
                nodo.listaClaves.set(i, claveNueva);
                return;
            }
        }
        for (NodoArbolBMas hijo : nodo.listaHijos) {
            actualizarClavePadre(hijo, claveVieja, claveNueva);
        }
    }

    /**
     * Rebalancea el árbol tras una eliminación, fusionando o redistribuyendo nodos.
     */
    private void rebalancear(NodoArbolBMas padre, int indiceHijo) {
        int minClaves = (orden - 1) / 2;
        NodoArbolBMas hijo = padre.listaHijos.get(indiceHijo);

        if (hijo.listaClaves.size() >= minClaves) return; // No hace falta rebalancear

        // Intentar tomar prestado del hermano derecho
        if (indiceHijo < padre.listaHijos.size() - 1) {
            NodoArbolBMas hermano = padre.listaHijos.get(indiceHijo + 1);
            if (hermano.listaClaves.size() > minClaves) {
                // Rotar desde la derecha
                if (hijo.esHoja) {
                    hijo.listaClaves.add(hermano.listaClaves.remove(0));
                    hijo.listaValores.add(hermano.listaValores.remove(0));
                    padre.listaClaves.set(indiceHijo, hermano.listaClaves.get(0));
                } else {
                    hijo.listaClaves.add(padre.listaClaves.get(indiceHijo));
                    padre.listaClaves.set(indiceHijo, hermano.listaClaves.remove(0));
                    hijo.listaHijos.add(hermano.listaHijos.remove(0));
                }
                return;
            }
        }

        // Intentar tomar prestado del hermano izquierdo
        if (indiceHijo > 0) {
            NodoArbolBMas hermano = padre.listaHijos.get(indiceHijo - 1);
            if (hermano.listaClaves.size() > minClaves) {
                // Rotar desde la izquierda
                int ultimoIdx = hermano.listaClaves.size() - 1;
                if (hijo.esHoja) {
                    hijo.listaClaves.add(0, hermano.listaClaves.remove(ultimoIdx));
                    hijo.listaValores.add(0, hermano.listaValores.remove(ultimoIdx));
                    padre.listaClaves.set(indiceHijo - 1, hijo.listaClaves.get(0));
                } else {
                    hijo.listaClaves.add(0, padre.listaClaves.get(indiceHijo - 1));
                    padre.listaClaves.set(indiceHijo - 1, hermano.listaClaves.remove(ultimoIdx));
                    hijo.listaHijos.add(0, hermano.listaHijos.remove(hermano.listaHijos.size() - 1));
                }
                return;
            }
        }

        // Fusionar con un hermano
        if (indiceHijo < padre.listaHijos.size() - 1) {
            // Fusionar con hermano derecho
            NodoArbolBMas hermano = padre.listaHijos.get(indiceHijo + 1);
            if (!hijo.esHoja) {
                hijo.listaClaves.add(padre.listaClaves.get(indiceHijo));
            }
            hijo.listaClaves.addAll(hermano.listaClaves);
            hijo.listaValores.addAll(hermano.listaValores);
            hijo.listaHijos.addAll(hermano.listaHijos);
            if (hijo.esHoja) hijo.siguiente = hermano.siguiente;
            padre.listaClaves.remove(indiceHijo);
            padre.listaHijos.remove(indiceHijo + 1);
        } else {
            // Fusionar con hermano izquierdo
            NodoArbolBMas hermano = padre.listaHijos.get(indiceHijo - 1);
            if (!hermano.esHoja) {
                hermano.listaClaves.add(padre.listaClaves.get(indiceHijo - 1));
            }
            hermano.listaClaves.addAll(hijo.listaClaves);
            hermano.listaValores.addAll(hijo.listaValores);
            hermano.listaHijos.addAll(hijo.listaHijos);
            if (hermano.esHoja) hermano.siguiente = hijo.siguiente;
            padre.listaClaves.remove(indiceHijo - 1);
            padre.listaHijos.remove(indiceHijo);
        }
    }

    // ============================================================
    // --- MÉTODO: RECORRER RANGO ---
    // Busca la clave de inicio y recorre las siguientes n hojas enlazadas.
    // ============================================================
    public void recorrerRango(int claveInicio, int n) {
        NodoArbolBMas hoja = encontrarHoja(raiz, claveInicio);

        if (hoja == null) {
            System.out.println("  No se encontró la clave " + claveInicio + " en el árbol.");
            return;
        }

        System.out.println("  Recorrido de rango desde clave " + claveInicio + " (" + n + " elementos):");
        int contador = 0;
        boolean encontrado = false;

        // Recorrer hojas enlazadas
        while (hoja != null && contador < n) {
            for (int i = 0; i < hoja.listaClaves.size() && contador < n; i++) {
                if (!encontrado && hoja.listaClaves.get(i) < claveInicio) continue;
                encontrado = true;
                System.out.println("    Clave: " + hoja.listaClaves.get(i) + " | Valor: " + hoja.listaValores.get(i));
                contador++;
            }
            hoja = hoja.siguiente;
        }

        if (contador == 0) {
            System.out.println("  No se encontraron elementos a partir de la clave " + claveInicio + ".");
        }
    }

    /**
     * Navega hasta la hoja que debería contener la clave dada.
     */
    private NodoArbolBMas encontrarHoja(NodoArbolBMas nodo, int clave) {
        if (nodo.esHoja) return nodo;

        int i = 0;
        while (i < nodo.listaClaves.size() && clave >= nodo.listaClaves.get(i)) {
            i++;
        }
        return encontrarHoja(nodo.listaHijos.get(i), clave);
    }

    // ============================================================
    // --- MÉTODO: MOSTRAR ÁRBOL ---
    // Imprime el contenido del árbol de forma visual por niveles.
    // ============================================================
    public void mostrarArbol() {
        if (raiz.listaClaves.isEmpty()) {
            System.out.println("  El árbol está vacío.");
            return;
        }

        System.out.println("  --- ESTRUCTURA DEL ÁRBOL B+ ---");
        mostrarNivel(raiz, 0);

        System.out.println("\n  --- HOJAS ENLAZADAS (datos) ---");
        NodoArbolBMas hoja = encontrarHoja(raiz, Integer.MIN_VALUE);
        StringBuilder sb = new StringBuilder("  ");
        while (hoja != null) {
            sb.append(hoja.listaClaves.toString());
            if (hoja.siguiente != null) sb.append(" -> ");
            hoja = hoja.siguiente;
        }
        System.out.println(sb.toString());
    }

    private void mostrarNivel(NodoArbolBMas nodo, int nivel) {
        String sangria = "  " + "    ".repeat(nivel);
        String tipo = nodo.esHoja ? "[HOJA]" : "[INTERNO]";
        System.out.println(sangria + tipo + " Claves: " + nodo.listaClaves);

        if (!nodo.esHoja) {
            for (NodoArbolBMas hijo : nodo.listaHijos) {
                mostrarNivel(hijo, nivel + 1);
            }
        }
    }
}