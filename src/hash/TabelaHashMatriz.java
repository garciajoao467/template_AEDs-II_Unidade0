package hash;

import arvore.IMapeamento;

import java.util.NoSuchElementException;
import java.util.function.Predicate;

/**
 * MODELO 3 DE TABELA HASH: Matriz de Compartimentos `Entrada<K, V>[][] tabela`
 * Aparece no Exercício 10 da Lista de ABB, AVL e Tabelas Hash!
 *
 * Cada linha `lin = funcaoHash(chave)` tem `colunas` espaços para acomodar colisões naquela linha!
 */
public class TabelaHashMatriz<K, V> implements IMapeamento<K, V> {

    private Entrada<K, V>[][] tabela;
    private int linhas;
    private int colunas;
    private int tamanho;

    @SuppressWarnings("unchecked")
    public TabelaHashMatriz(int linhas, int colunas) {
        this.linhas = linhas;
        this.colunas = colunas;
        this.tamanho = 0;
        this.tabela = (Entrada<K, V>[][]) new Entrada<?, ?>[linhas][colunas];
    }

    private int funcaoHash(K chave) {
        return Math.abs(chave.hashCode()) % linhas;
    }

    @Override
    public boolean vazia() {
        return tamanho == 0;
    }

    @Override
    public int tamanho() {
        return tamanho;
    }

    @Override
    public int inserir(K chave, V item) {
        int lin = funcaoHash(chave);
        int primeiraRemovida = -1;

        for (int col = 0; col < colunas; col++) {
            Entrada<K, V> atual = tabela[lin][col];
            if (atual == null) {
                int destino = (primeiraRemovida != -1) ? primeiraRemovida : col;
                tabela[lin][destino] = new Entrada<>(chave, item);
                tamanho++;
                return tamanho;
            } else if (!atual.isValid()) {
                if (primeiraRemovida == -1) {
                    primeiraRemovida = col;
                }
            } else if (atual.getChave().equals(chave)) {
                atual.setValor(item);
                return tamanho;
            }
        }

        if (primeiraRemovida != -1) {
            tabela[lin][primeiraRemovida] = new Entrada<>(chave, item);
            tamanho++;
            return tamanho;
        }
        throw new IllegalStateException("Compartimento cheio para a chave: " + chave);
    }

    @Override
    public V pesquisar(K chave) {
        int lin = funcaoHash(chave);
        for (int col = 0; col < colunas; col++) {
            Entrada<K, V> atual = tabela[lin][col];
            if (atual == null) break;
            if (atual.isValid() && atual.getChave().equals(chave)) {
                return atual.getValor();
            }
        }
        throw new NoSuchElementException("Chave não encontrada: " + chave);
    }

    @Override
    public V remover(K chave) {
        int lin = funcaoHash(chave);
        for (int col = 0; col < colunas; col++) {
            Entrada<K, V> atual = tabela[lin][col];
            if (atual == null) break;
            if (atual.isValid() && atual.getChave().equals(chave)) {
                atual.setValid(false);
                tamanho--;
                return atual.getValor();
            }
        }
        throw new NoSuchElementException("Chave não encontrada: " + chave);
    }

    /**
     * EXERCÍCIO 10 DA LISTA DE HASH:
     * Remove da tabela atual os mapeamentos chave-valor que NÃO atendem à condição (`!condicao.test(valor)`)
     * e retorna uma NOVA `TabelaHashMatriz<K, V>`, de mesma natureza e dimensões, contendo as entradas removidas!
     *
     * TRADUÇÃO DO PREDICATE PARA PYTHON:
     * Em Python: `if not condicao(valor):`
     * Em Java:   `if (!condicao.test(valor))`
     */
    public TabelaHashMatriz<K, V> removerQuemNaoAtende(Predicate<V> condicao) {
        // Dica: se na prova não existir atributo `linhas`, use `tabela.length`; para `colunas`, use `tabela[0].length`!
        int qtdLinhas = tabela.length;
        int qtdColunas = tabela[0].length;

        TabelaHashMatriz<K, V> removidos = new TabelaHashMatriz<>(qtdLinhas, qtdColunas);

        for (int i = 0; i < qtdLinhas; i++) {
            for (int j = 0; j < qtdColunas; j++) {
                Entrada<K, V> entrada = tabela[i][j];
                if (entrada != null && entrada.isValid()) {
                    V valor = entrada.getValor();
                    if (!condicao.test(valor)) {
                        // Remove da tabela original (usando remover(chave) ou entrada.setValid(false))
                        remover(entrada.getChave());
                        // Insere na nova tabela de removidos
                        removidos.inserir(entrada.getChave(), valor);
                    }
                }
            }
        }

        return removidos;
    }

    @Override
    public String percorrer() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < tabela.length; i++) {
            for (int j = 0; j < tabela[i].length; j++) {
                if (tabela[i][j] != null && tabela[i][j].isValid()) {
                    sb.append("[").append(i).append(",").append(j).append("] ").append(tabela[i][j]).append(" ");
                }
            }
        }
        return sb.toString().trim();
    }
}
