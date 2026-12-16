package termo.ui;

import javax.swing.*;
import java.awt.*;
import termo.core.JogoTermo;

/**
 * Representa graficamente uma única tentativa do jogador no jogo TERMO.
 * 
 * Cada tentativa é exibida como uma linha de 5 quadrados (JLabels),
 * onde cada quadrado representa uma letra da tentativa.
 * As cores dos quadrados indicam o feedback do jogo:
 * - Cinza: letra ausente na palavra secreta
 * - Amarelo: letra presente, mas na posição errada
 * - Verde: letra correta na posição correta
 */
public class PainelTentativa extends JPanel {
    private static final long serialVersionUID = 1L;

    private JLabel[] labelsLetras; // Array de JLabels para cada letra
    private static final int TAMANHO_QUADRADO = 60; // Largura e altura de cada quadrado
    private static final int ESPACAMENTO = 5; // Espaçamento entre os quadrados

    // Cores de feedback para as letras
    private static final Color COR_PADRAO = Color.WHITE;         // Estado inicial ou reset
    private static final Color COR_AUSENTE = Color.LIGHT_GRAY;   // Cinza: letra não está na palavra
    private static final Color COR_POSICAO_ERRADA = Color.YELLOW; // Amarelo: letra na posição errada
    private static final Color COR_CORRETA = Color.GREEN;       // Verde: letra correta na posição correta

    /**
     * Construtor do PainelTentativa.
     * Inicializa o painel e seus componentes gráficos.
     */
    public PainelTentativa() {        
        // A inicialização real dos JLabels ocorre no método initPainel()
    }

    /**
     * Inicializa os labels que representam cada letra do painel.
     * Deve ser chamado após a criação do objeto PainelTentativa.
     */
    public void initPainel() {
        setLayout(new FlowLayout(FlowLayout.CENTER, ESPACAMENTO, 0));

        labelsLetras = new JLabel[JogoTermo.TAMANHO_PALAVRA];
        for (int i = 0; i < JogoTermo.TAMANHO_PALAVRA; i++) {
            JLabel label = new JLabel(""); // Inicia sem texto
            label.setPreferredSize(new Dimension(TAMANHO_QUADRADO, TAMANHO_QUADRADO));
            label.setOpaque(true); // Permite exibir a cor de fundo
            label.setBackground(COR_PADRAO); // Cor inicial
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setVerticalAlignment(SwingConstants.CENTER);
            label.setFont(new Font("Arial", Font.BOLD, 36)); // Fonte para exibir a letra
            label.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1)); // Borda preta

            labelsLetras[i] = label;
            add(label); 
        }
    }

    /**
     * Define a palavra exibida no painel.
     * Cada letra ocupa um quadrado, e o restante é deixado vazio.
     * 
     * @param palavra Palavra a ser exibida (deve ter até 5 letras)
     */
    public void setPalavra(String palavra) {
        for (int i = 0; i < JogoTermo.TAMANHO_PALAVRA; i++) {
            if (i < palavra.length()) {
                labelsLetras[i].setText(String.valueOf(palavra.charAt(i)).toUpperCase());
            } else {
                labelsLetras[i].setText("");
            }
            labelsLetras[i].setBackground(COR_PADRAO); // Reset da cor ao definir nova palavra
        }
    }

    /**
     * Atualiza as cores dos quadrados de acordo com o feedback da tentativa.
     * 
     * @param feedback Array de inteiros indicando o estado de cada letra (0: ausente, 1: posição errada, 2: correta)
     */
    public void atualizarCores(int[] feedback) {
        if (feedback == null || feedback.length != JogoTermo.TAMANHO_PALAVRA) {
            System.err.println("Feedback inválido para atualização das cores.");
            return;
        }

        for (int i = 0; i < JogoTermo.TAMANHO_PALAVRA; i++) {
            Color cor;
            switch (feedback[i]) {
                case JogoTermo.FEEDBACK_AUSENTE:
                    cor = COR_AUSENTE;
                    break;
                case JogoTermo.FEEDBACK_POSICAO_ERRADA:
                    cor = COR_POSICAO_ERRADA;
                    break;
                case JogoTermo.FEEDBACK_CORRETA:
                    cor = COR_CORRETA;
                    break;
                default:
                    cor = COR_PADRAO; // Para valores inesperados
            }
            labelsLetras[i].setBackground(cor);
        }
    }

    /**
     * Reseta o painel para o estado inicial:
     * Letras vazias e cores padrão.
     */
    public void resetar() {
        for (JLabel label : labelsLetras) {
            label.setText("");
            label.setBackground(COR_PADRAO);
        }
    }
}
