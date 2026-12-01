package modelo_prova;

import java.util.Comparator;

/**
 * CORREÇÃO EXATA DO QUE ACONTECEU NA SUA PROVA 1!
 *
 * Compare o que você tinha antes (só funcionava para int[]) vs Genérico T[]:
 * - Antes (int[]):     if (array[j] <= pivot)
 * - Agora (Genérico):  if (comparador.compare(dados[j], pivot) <= 0)
 *
 * - Antes (int[]):     int temp = array[i];
 * - Agora (Genérico):  T temp = dados[i];
 *
 * É SÓ ISSO que muda de int para tipo genérico <T>!
 */
public class QuickSortGenerico<T extends Comparable<T>> {

    private Comparator<T> comparador;

    // Construtor 1: sem parâmetros -> usa o compareTo padrão da classe T!
    public QuickSortGenerico() {
        this.comparador = (a, b) -> a.compareTo(b); // igual a T::compareTo
    }

    // Construtor 2: recebe um Comparator customizado (por nome, por valor, por data...)
    public QuickSortGenerico(Comparator<T> comparador) {
        this.comparador = comparador;
    }

    public T[] ordenar(T[] dados) {
        if (dados != null && dados.length > 1) {
            quickSortRec(dados, 0, dados.length - 1);
        }
        return dados;
    }

    private void quickSortRec(T[] dados, int inicio, int fim) {
        if (inicio < fim) {
            int posPivo = particionar(dados, inicio, fim);
            quickSortRec(dados, inicio, posPivo - 1);
            quickSortRec(dados, posPivo + 1, fim);
        }
    }

    private int particionar(T[] dados, int inicio, int fim) {
        T pivo = dados[fim];
        int i = inicio - 1;

        for (int j = inicio; j < fim; j++) {
            // AQUI ESTÁ O SEGREDO: em vez de `dados[j] <= pivo`, usamos `comparador.compare(...) <= 0`!
            if (comparador.compare(dados[j], pivo) <= 0) {
                i++;
                trocar(dados, i, j);
            }
        }
        trocar(dados, i + 1, fim);
        return i + 1;
    }

    private void trocar(T[] dados, int i, int j) {
        T temp = dados[i];
        dados[i] = dados[j];
        dados[j] = temp;
    }
}
