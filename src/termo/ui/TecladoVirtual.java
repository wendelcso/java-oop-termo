package termo.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import termo.core.JogoTermo;

/**
 * Implementa um teclado virtual gráfico para entrada de palavras no jogo TERMO.
 * 
 * Permite ao jogador:
 * - Digitar letras
 * - Apagar letras
 * - Submeter a palavra
 * 
 * As cores das teclas refletem o feedback do jogo:
 * - Cinza escuro: letra ausente na palavra secreta
 * - Amarelo: letra presente na palavra, mas na posição errada
 * - Verde: letra correta na posição correta
 */
public class TecladoVirtual extends JPanel {
    private static final long serialVersionUID = 1L;

    private TelaPrincipal telaPrincipal; // Referência para callbacks na TelaPrincipal
    private transient Map<Character, JButton> mapaBotoesTeclado; // Mapeia letras para botões
    private transient Map<Character, JButton> botoesPorLetra;   // Mesma referência para compatibilidade

    // Cores das teclas
    private static final Color COR_TECLA_PADRAO = new Color(210, 210, 210);
    private static final Color COR_TECLA_AUSENTE = new Color(120, 124, 126);
    private static final Color COR_TECLA_POSICAO_ERRADA = new Color(201, 180, 88);
    private static final Color COR_TECLA_CORRETA = new Color(106, 170, 100);

    /**
     * Construtor do TecladoVirtual.
     * 
     * @param telaPrincipal Instância da TelaPrincipal para callbacks (adicionar letras, remover, enter)
     */
    public TecladoVirtual(TelaPrincipal telaPrincipal) {
        this.telaPrincipal = telaPrincipal;
        this.mapaBotoesTeclado = new HashMap<>();
        this.botoesPorLetra = this.mapaBotoesTeclado; // Mesma referência
    }

    /**
     * Inicializa o teclado virtual.
     * Define layout, cria os botões e reseta suas cores.
     */
    public void initTeclado() {
        setLayout(new BorderLayout(5, 5));
        initComponents();
        resetarTeclado();
    }

    /**
     * Cria os botões e organiza em linhas (QWERTY).
     */
    private void initComponents() {
        JPanel keyboardPanel = new JPanel(new GridLayout(3, 1, 5, 5));

        keyboardPanel.add(createRowPanel("qwertyuiop"));
        keyboardPanel.add(createRowPanel("asdfghjkl"));

        // Terceira linha com Z-X-C-V-B-N-M + Enter + Backspace
        JPanel lastRowPanel = createRowPanel("zxcvbnm");

        JButton btnEnter = new JButton("Enter");
        btnEnter.setFont(new Font("Arial", Font.BOLD, 10));
        btnEnter.setPreferredSize(new Dimension(60, 40));
        btnEnter.addActionListener(_ -> {
            telaPrincipal.processarEnter();
            telaPrincipal.requestFocusInWindow();
        });
        lastRowPanel.add(btnEnter, 0);

        JButton btnBackspace = new JButton("←");
        btnBackspace.setFont(new Font("Arial", Font.BOLD, 18));
        btnBackspace.setPreferredSize(new Dimension(60, 40));
        btnBackspace.addActionListener(_ -> {
            telaPrincipal.removerUltimaLetra();
            telaPrincipal.requestFocusInWindow();
        });
        lastRowPanel.add(btnBackspace);

        keyboardPanel.add(lastRowPanel);
        add(keyboardPanel, BorderLayout.CENTER);
    }

    /**
     * Cria uma linha de botões do teclado.
     * 
     * @param letters Letras dessa linha
     * @return JPanel com os botões
     */
    private JPanel createRowPanel(String letters) {
        JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 4));
        for (char c : letters.toCharArray()) {
            JButton button = new JButton(String.valueOf(c).toUpperCase());
            button.setFont(new Font("Arial", Font.BOLD, 11));
            button.setPreferredSize(new Dimension(47, 47));
            button.setBackground(COR_TECLA_PADRAO);
            button.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    telaPrincipal.adicionarLetra(c);
                    telaPrincipal.requestFocusInWindow();
                }
            });
            mapaBotoesTeclado.put(c, button);
            rowPanel.add(button);
        }
        return rowPanel;
    }

    /**
     * Atualiza as cores das teclas com base no feedback da tentativa.
     * Prioridade: Verde > Amarelo > Cinza
     * 
     * @param palavraTentada Palavra digitada
     * @param feedback Array de feedback do JogoTermo
     */
    public void atualizarCoresDasTeclas(String palavraTentada, int[] feedback) {
        Set<Character> letrasProcessadas = new java.util.HashSet<>();

        for (int i = 0; i < JogoTermo.TAMANHO_PALAVRA; i++) {
            char letra = Character.toLowerCase(palavraTentada.charAt(i));
            JButton button = mapaBotoesTeclado.get(letra);

            if (button != null) {
                Color corAtual = button.getBackground();

                switch (feedback[i]) {
                    case JogoTermo.FEEDBACK_CORRETA:
                        button.setBackground(COR_TECLA_CORRETA);
                        letrasProcessadas.add(letra);
                        break;
                    case JogoTermo.FEEDBACK_POSICAO_ERRADA:
                        if (corAtual != COR_TECLA_CORRETA) {
                            button.setBackground(COR_TECLA_POSICAO_ERRADA);
                            letrasProcessadas.add(letra);
                        }
                        break;
                    case JogoTermo.FEEDBACK_AUSENTE:
                        if (corAtual != COR_TECLA_CORRETA && corAtual != COR_TECLA_POSICAO_ERRADA) {
                            button.setBackground(COR_TECLA_AUSENTE);
                            letrasProcessadas.add(letra);
                        }
                        break;
                }
            }
        }
    }

    /**
     * Reseta todas as teclas para a cor padrão.
     * Chamado ao iniciar uma nova partida.
     */
    public void resetarTeclado() {
        for (JButton button : mapaBotoesTeclado.values()) {
            button.setBackground(COR_TECLA_PADRAO);
        }
    }

    /**
     * Atualiza as cores das teclas com base em um mapa de estado das letras.
     * Útil para sincronizar o teclado com o histórico do usuário.
     * 
     * @param estadoDasLetras Mapa letra -> feedback
     */
    public void atualizarCoresTeclas(Map<Character, Integer> estadoDasLetras) {
        for (Map.Entry<Character, JButton> entry : botoesPorLetra.entrySet()) {
            char letra = entry.getKey();
            JButton botao = entry.getValue();
            int estado = estadoDasLetras.getOrDefault(letra, -1);

            switch (estado) {
                case JogoTermo.FEEDBACK_CORRETA:
                    botao.setBackground(Color.GREEN);
                    botao.setForeground(Color.BLACK);
                    break;
                case JogoTermo.FEEDBACK_POSICAO_ERRADA:
                    botao.setBackground(Color.YELLOW);
                    botao.setForeground(Color.BLACK);
                    break;
                case JogoTermo.FEEDBACK_AUSENTE:
                    botao.setBackground(Color.LIGHT_GRAY);
                    botao.setForeground(Color.BLACK);
                    break;
                default:
                    botao.setBackground(Color.WHITE);
                    botao.setForeground(Color.BLACK);
            }
        }
    }
}
