package termo.core;

import java.util.List;
import java.util.Random;
import java.util.ArrayList;
import termo.model.Usuario;

/**
 * Classe responsável por gerenciar a lógica central do jogo TERMO.
 * 
 * Funcionalidades principais:
 * - Seleção de palavra secreta.
 * - Processamento de tentativas do jogador.
 * - Controle do estado do jogo (tentativas restantes, vitória/derrota).
 * - Integração com a classe Usuario para atualizar estatísticas do jogador logado.
 */
public class JogoTermo {
    private String palavraSecreta; // Palavra a ser adivinhada na partida atual
    private int tentativasRestantes; // Contador de tentativas restantes
    private List<String> palavrasDisponiveis; // Banco de palavras carregadas
    private List<String> palavrasUtilizadasNaSessao; // Para evitar repetição de palavras na mesma sessão
    private Usuario usuarioAtual; // Usuário logado, usado para atualizar estatísticas

    public static final int NUM_TENTATIVAS_MAX = 6; // Número máximo de tentativas por partida
    public static final int TAMANHO_PALAVRA = 5; // Todas as palavras têm 5 letras

    // Códigos de feedback para letras (cores do jogo):
    public static final int FEEDBACK_AUSENTE = 0;         // Cinza: letra não está na palavra
    public static final int FEEDBACK_POSICAO_ERRADA = 1; // Amarelo: letra na palavra, mas posição errada
    public static final int FEEDBACK_CORRETA = 2;        // Verde: letra na palavra e posição correta

    /**
     * Construtor do jogo.
     * 
     * @param palavras Lista de palavras válidas para o jogo (não nula/vazia)
     * @param usuarioAtual Usuário logado
     */
    public JogoTermo(List<String> palavras, Usuario usuarioAtual) {
        if (palavras == null || palavras.isEmpty()) {
            throw new IllegalArgumentException("A lista de palavras não pode ser nula ou vazia.");
        }
        this.palavrasDisponiveis = palavras;
        this.usuarioAtual = usuarioAtual;
        this.palavrasUtilizadasNaSessao = new ArrayList<>();
    }

    // JogoTermo.java
    /**
    * Inicia uma nova partida.
    * - Redefine o número de tentativas.
        * - Seleciona uma nova palavra secreta.
     * - Incrementa o total de jogos do usuário logado.
     * @return true se o banco de palavras foi esgotado e reiniciado, false caso contrário.
     */
    public boolean iniciarNovaPartida() {
        boolean bancoEsgotado = false;
        if (palavrasUtilizadasNaSessao.size() >= palavrasDisponiveis.size()) {
            palavrasUtilizadasNaSessao.clear();
            bancoEsgotado = true;
        }
    
        if (usuarioAtual != null) {
            usuarioAtual.incrementarTotalDeJogos();
        }
        this.tentativasRestantes = NUM_TENTATIVAS_MAX;
        selecionarNovaPalavraSecreta();
        return bancoEsgotado;
    }

    /**
     * Seleciona aleatoriamente uma nova palavra secreta do banco de palavras.
     * Garante que a palavra não tenha sido utilizada anteriormente na sessão atual.
     */
    private void selecionarNovaPalavraSecreta() {
    if (palavrasUtilizadasNaSessao.size() == palavrasDisponiveis.size()) {
        // Lidar com o caso de todas as palavras terem sido usadas na sessão
        System.out.println("Todas as palavras do banco foram utilizadas nesta sessão. Reiniciando o banco de palavras.");
        palavrasUtilizadasNaSessao.clear(); // Limpa a lista para permitir novas partidas
    }

    Random random = new Random();
    String novaPalavra;
    do {
        if (palavrasDisponiveis.isEmpty()) {
            throw new IllegalStateException("O banco de palavras está vazio.");
        }
        novaPalavra = palavrasDisponiveis.get(random.nextInt(palavrasDisponiveis.size()));
    } while (palavrasUtilizadasNaSessao.contains(novaPalavra));

    this.palavraSecreta = novaPalavra;
    palavrasUtilizadasNaSessao.add(novaPalavra);

    System.out.println("DEBUG: Palavra Secreta (apenas para teste): " + palavraSecreta);
}

    // Getters
    public String getPalavraSecreta() {
        return palavraSecreta;
    }

    public int getTentativasRestantes() {
        return tentativasRestantes;
    }

    public List<String> getPalavrasDisponiveis() {
        return palavrasDisponiveis;
    }

    public Usuario getUsuarioAtual() {
        return usuarioAtual;
    }

    /**
     * Processa a tentativa do jogador.
     * - Verifica tamanho da palavra.
     * - Compara letra a letra com a palavra secreta.
     * - Gera um array de feedback (0=ausente, 1=posição errada, 2=correta).
     * - Atualiza número de tentativas restantes.
     * - Atualiza estatísticas do usuário (vitória/derrota).
     * 
     * @param tentativa Palavra tentada pelo jogador
     * @return Array de feedback; null se tentativa inválida
     */
    public int[] processarTentativa(String tentativa) {
        if (tentativa == null || tentativa.length() != TAMANHO_PALAVRA) {
            System.err.println("Erro: A tentativa deve ter " + TAMANHO_PALAVRA + " letras.");
            return null;
        }

        String tentativaNormalizada = normalizarPalavra(tentativa);
        String palavraSecretaNormalizada = normalizarPalavra(palavraSecreta);

        int[] feedback = new int[TAMANHO_PALAVRA];
        char[] secretaChars = palavraSecretaNormalizada.toCharArray();
        char[] tentativaChars = tentativaNormalizada.toCharArray();

        // 1. Letras corretas na posição correta (VERDE)
        for (int i = 0; i < TAMANHO_PALAVRA; i++) {
            if (tentativaChars[i] == secretaChars[i]) {
                feedback[i] = FEEDBACK_CORRETA;
                secretaChars[i] = '_';
                tentativaChars[i] = '#';
            }
        }

        // 2. Letras corretas na posição errada (AMARELO)
        for (int i = 0; i < TAMANHO_PALAVRA; i++) {
            if (feedback[i] == FEEDBACK_AUSENTE) {
                for (int j = 0; j < TAMANHO_PALAVRA; j++) {
                    if (tentativaChars[i] == secretaChars[j]) {
                        feedback[i] = FEEDBACK_POSICAO_ERRADA;
                        secretaChars[j] = '_';
                        break;
                    }
                }
            }
        }

        tentativasRestantes--; // decrementa tentativas

        // Atualiza estatísticas do usuário
        if (isVitoria(tentativaNormalizada)) {
            if (usuarioAtual != null) usuarioAtual.registrarVitoria();
        } else if (isFimDeJogo()) {
            if (usuarioAtual != null) usuarioAtual.registrarDerrota();
        }

        return feedback;
    }

    /**
     * Normaliza uma palavra:
     * - Remove acentos
     * - Converte 'ç' para 'c'
     * - Converte para minúsculas
     * 
     * Útil para validação e comparação de palavras.
     */
    public String normalizarPalavra(String palavra) {
        String normalizada = palavra.toLowerCase()
                .replace('á', 'a').replace('à', 'a').replace('ã', 'a').replace('â', 'a')
                .replace('é', 'e').replace('ê', 'e')
                .replace('í', 'i')
                .replace('ó', 'o').replace('ô', 'o').replace('õ', 'o')
                .replace('ú', 'u')
                .replace('ç', 'c');
        return normalizada;
    }

    /**
     * Verifica se o jogo terminou (todas as tentativas usadas).
     * 
     * @return true se fim de jogo; false caso contrário
     */
    public boolean isFimDeJogo() {
        return tentativasRestantes <= 0;
    }

    /**
     * Verifica se a última tentativa do jogador acertou a palavra secreta.
     * 
     * @param ultimaTentativa Última palavra tentada
     * @return true se vitória; false caso contrário
     */
    public boolean isVitoria(String ultimaTentativa) {
        return normalizarPalavra(ultimaTentativa).equalsIgnoreCase(normalizarPalavra(palavraSecreta));
    }
}
