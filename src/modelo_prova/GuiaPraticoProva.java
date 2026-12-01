package modelo_prova;

import arvore.ABB;
import arvore.ABBReceitasProva;
import arvore.AVL;
import hash.TabelaHashAberta;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * COLA DE BOLSO EM CÓDIGO JAVA:
 * 1) Como ler arquivo .txt separado por ";" direto para ABB, AVL ou TabelaHash
 * 2) Como criar Comparators (por Nome, Preço, Data, Desempate)
 * 3) Como passar Lambdas (Predicate, Function, Consumer, Supplier, BiPredicate) na main!
 */
public class GuiaPraticoProva {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // =========================================================================
    // 1. EXEMPLOS DE COMPARATOR (Pode criar classe separada OU usar Lambda!)
    // =========================================================================

    // Opção A: Classe separada (igual ComparadorPorNome que faltou na Prova 1!)
    public static class ComparadorPorNome implements Comparator<ProdutoEvento> {
        @Override
        public int compare(ProdutoEvento a, ProdutoEvento b) {
            int cmp = a.getNome().compareToIgnoreCase(b.getNome());
            if (cmp != 0) return cmp;
            // Desempate por preço caso os nomes sejam iguais:
            return Double.compare(a.getPreco(), b.getPreco());
        }
    }

    // Opção B: Lambdas prontos de 1 linha (muito mais rápido se a prova deixar criar no App.java!)
    public static final Comparator<ProdutoEvento> COMP_POR_PRECO =
            (a, b) -> Double.compare(a.getPreco(), b.getPreco());

    public static final Comparator<ProdutoEvento> COMP_POR_PRECO_DECRESCENTE =
            (a, b) -> Double.compare(b.getPreco(), a.getPreco()); // inverteu a e b -> decrescente!

    public static final Comparator<ProdutoEvento> COMP_POR_DATA =
            (a, b) -> a.getData().compareTo(b.getData());

    // =========================================================================
    // 2. COMO LER ARQUIVO TXT E INSERIR NA ABB / AVL / HASH
    // =========================================================================

    public static ABBReceitasProva<Integer, ProdutoEvento> carregarABBPeloArquivo(String caminhoTxt) {
        ABBReceitasProva<Integer, ProdutoEvento> arvore = new ABBReceitasProva<>();

        try (BufferedReader br = new BufferedReader(new FileReader(caminhoTxt))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                if (linha.isBlank()) continue;

                String[] partes = linha.split(";");
                int codigo = Integer.parseInt(partes[0].trim());
                String nome = partes[1].trim();
                double preco = Double.parseDouble(partes[2].trim());
                int qtd = Integer.parseInt(partes[3].trim());
                LocalDate data = LocalDate.parse(partes[4].trim(), FORMATO_DATA);

                ProdutoEvento prod = new ProdutoEvento(codigo, nome, preco, qtd, data);
                // Chave = codigo (Integer), Valor = prod (ProdutoEvento)
                arvore.inserir(codigo, prod);
            }
        } catch (IOException e) {
            System.out.println("Erro ao ler arquivo: " + e.getMessage());
        }

        return arvore;
    }

    // =========================================================================
    // 3. COMO USAR AS INTERFACES FUNCIONAIS (PYTHON LAMBDA -> JAVA LAMBDA)
    // =========================================================================

    public static void demonstrarInterfacesFuncionais(ABBReceitasProva<Integer, ProdutoEvento> arvore) {
        // 1) Predicate<V>: recebe V, retorna boolean (em Python: lambda p: p.preco > 100.0)
        Predicate<ProdutoEvento> ehCaro = p -> p.getPreco() > 100.0;
        ABB<Integer, ProdutoEvento> apenasCaros = arvore.filtrar(ehCaro);
        System.out.println("Filtrados (> R$100): " + apenasCaros.percorrer());

        // 2) Consumer<V>: recebe V, faz algo sem retorno (em Python: lambda p: print(p.nome))
        Consumer<ProdutoEvento> imprimirNome = p -> System.out.println(" -> " + p.getNome());
        System.out.println("Imprimindo em ordem com Consumer:");
        arvore.aplicarEmOrdem(imprimirNome);

        // 3) Function<V, Double> e Function<V, Integer>: extrai um valor de V (em Python: lambda p: p.preco)
        Function<ProdutoEvento, Double> extrairPreco = p -> p.getPreco();
        Function<ProdutoEvento, Integer> extrairQtd = p -> p.getQuantidade();
        Object[] minMax = arvore.minMaxProduto(extrairPreco, extrairQtd);
        System.out.println("Menor valor em estoque (preço * qtd): " + minMax[0]);
        System.out.println("Maior valor em estoque (preço * qtd): " + minMax[1]);

        // 4) Supplier<V>: fábrica sem parâmetros () -> valor padrão (em Python: lambda: ProdutoPadrao)
        Supplier<ProdutoEvento> criadorPadrao =
                () -> new ProdutoEvento(-1, "SEM PRÓXIMO", 0.0, 0, LocalDate.now());
        ProdutoEvento suc = arvore.obterSucessorOuPadrao(50, criadorPadrao);
        System.out.println("Sucessor da chave 50: " + suc);

        // 5) BiPredicate<V, V>: recebe dois itens (a, b) e retorna boolean
        BiPredicate<ProdutoEvento, ProdutoEvento> mesmaQuantidade =
                (a, b) -> a.getQuantidade() == b.getQuantidade();
        System.out.println("Árvore equivalente a ela mesma? " + arvore.verificarEquivalencia(arvore, mesmaQuantidade));

        // 6) AVL e TabelaHash com os mesmos dados!
        AVL<String, ProdutoEvento> avlPorNome = new AVL<>(String::compareToIgnoreCase);
        arvore.aplicarEmOrdem(p -> avlPorNome.inserir(p.getNome(), p));
        System.out.println("AVL ordenada por Nome (ehAVL = " + avlPorNome.ehAVL() + "): " + avlPorNome.percorrer());

        TabelaHashAberta<Integer, ProdutoEvento> hash = new TabelaHashAberta<>(arvore);
        System.out.println("Tabela Hash criada a partir da ABB (colisões = " + hash.qtdeColisoes() + "): " + hash.percorrer());
    }
}
