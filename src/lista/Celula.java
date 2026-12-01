package lista;

/**
 * Célula genérica para Lista Encadeada, Pilha ou Fila.
 * Em Python seria:
 *   class Celula:
 *       def __init__(self, item=None):
 *           self.item = item
 *           self.proximo = None
 */
public class Celula<T> {

    private T item;
    private Celula<T> proximo;

    public Celula() {
        this.item = null;
        this.proximo = null;
    }

    public Celula(T item) {
        this.item = item;
        this.proximo = null;
    }

    public T getItem() {
        return item;
    }

    public void setItem(T item) {
        this.item = item;
    }

    public Celula<T> getProximo() {
        return proximo;
    }

    public void setProximo(Celula<T> proximo) {
        this.proximo = proximo;
    }
}
