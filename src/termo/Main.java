package termo;

import javax.swing.JOptionPane;
import java.io.IOException;
import java.util.List;
import termo.persistence.BancoDePalavras;
import termo.persistence.GerenciadorUsuarios;
import termo.ui.TelaLogin;

/**
 * Classe principal para iniciar o jogo TERMO.
 * * Responsabilidades:
 * - Verificar argumentos de linha de comando para o caminho do arquivo de palavras.
 * - Carregar o banco de palavras usando BancoDePalavras.
 * - Inicializar o GerenciadorUsuarios para autenticação e cadastro.
 * - Abrir a interface gráfica de login (TelaLogin) em uma thread de evento Swing.
 */
public class Main {
    public static void main(String[] args) {
        // Define o caminho do arquivo de palavras internamente no código
        String caminhoArquivoPalavras = "data/palavras.txt";
        List<String> palavrasDoJogo = null;

        // Carrega as palavras do arquivo usando BancoDePalavras
        try {
            palavrasDoJogo = BancoDePalavras.carregarPalavras(caminhoArquivoPalavras);
            System.out.println("Banco de palavras carregado com sucesso! Total de palavras: " + palavrasDoJogo.size());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                null,
                "Erro ao carregar o banco de palavras do arquivo:\n" + e.getMessage() +
                "\nVerifique se o arquivo 'data/palavras.txt' existe a partir do diretório de execução.",
                "Erro de Carregamento",
                JOptionPane.ERROR_MESSAGE
            );
            System.exit(1);
        }

        // Armazena a lista de palavras em variável final para uso dentro de lambdas
        final List<String> finalPalavrasDoJogo = palavrasDoJogo; 

        // Inicializa o GerenciadorUsuarios, responsável por autenticação, cadastro e persistência de dados
        GerenciadorUsuarios gerenciadorUsuarios = new GerenciadorUsuarios();

        // Inicia a Tela de Login na Event Dispatch Thread (requisito do Swing)
        
        // TelaLogin recebe o gerenciador de usuários e a lista de palavras do jogo
        TelaLogin telaLogin = new TelaLogin(gerenciadorUsuarios, finalPalavrasDoJogo);
        telaLogin.initTelaLogin(); // Inicializa e exibe a tela de login
    }
}
