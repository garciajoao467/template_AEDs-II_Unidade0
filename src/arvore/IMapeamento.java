package arvore;

/**
 * Interface padrão de Mapeamento <K, V> (Chave -> Valor) usada nas aulas e provas.
 * K = Tipo da Chave (ex: Integer, String, Codigo)
 * V = Tipo do Valor/Item guardado (ex: Produto, Ingresso, Funcionario)
 *
 * Em Python, pense nisto como um dict[K, V], mas implementado com Árvore ou Tabela Hash!
 */
public interface IMapeamento<K, V> {
    int inserir(K chave, V item);
    V pesquisar(K chave);
    V remover(K chave);
    boolean vazia();
    int tamanho();
    String percorrer();
}
