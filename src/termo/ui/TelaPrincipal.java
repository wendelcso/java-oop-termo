package termo.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import termo.core.JogoTermo;
import termo.model.Usuario;
import termo.persistence.GerenciadorUsuarios;

// Tela principal do jogo TERMO.
// Representa a interface gráfica completa, exibindo o estado do jogo,
// estatísticas do usuário logado e permitindo interação via teclado físico ou virtual.
// Inclui validação para garantir que apenas palavras do dicionário possam ser submetidas.

public class TelaPrincipal extends JFrame implements KeyListener {
    private static final long serialVersionUID = 1L;

    // Referências para a lógica do jogo, gerenciamento de usuários e usuário logado
    private transient JogoTermo jogoTermo;
    private transient GerenciadorUsuarios gerenciadorUsuarios;
    private Usuario usuarioLogado;

    // Componentes da interface gráfica para exibir informações do usuário e do jogo
    private JLabel lblTotalJogos;
    private JLabel lblPartidasGanhas;
    private JLabel lblPartidasPerdidas;
    private JLabel lblSequenciaVitorias;
    private JLabel lblMelhorSequencia;
    private JLabel lblTentativasRestantes;
    private JLabel lblLetrasCorretas;
    private JLabel lblLetrasErradas;

    // Painel principal para exibir tentativas
    private JPanel painelTentativas;
    
    // Teclado virtual para entrada de letras
    private TecladoVirtual tecladoVirtual;

    // Botões de controle do jogo
    private JButton btnNovaPartida;
    private JButton btnSair;

    // Lista para controlar os paineis de cada tentativa
    private transient List<PainelTentativa> paineisDasTentativas;

    // Campo para a palavra que está sendo digitada atualmente
    private StringBuilder palavraAtualComum;

    // Labels para exibir a palavra digitada visualmente
    private JLabel[] labelsCampoEntradaVisual;

    // Mapa para armazenar o estado (feedback) de cada letra digitada
    private transient Map<Character, Integer> estadoDasLetrasDigitadas;

    // Construtor da TelaPrincipal
    public TelaPrincipal(JogoTermo jogoTermo, GerenciadorUsuarios gerenciadorUsuarios, Usuario usuarioLogado) {
        this.jogoTermo = jogoTermo;
        this.gerenciadorUsuarios = gerenciadorUsuarios;
        this.usuarioLogado = usuarioLogado;
        this.paineisDasTentativas = new ArrayList<>();
        this.palavraAtualComum = new StringBuilder();
        this.estadoDasLetrasDigitadas = new HashMap<>();
    }

    // Inicializa a interface da TelaPrincipal
    public void initTelaPrincipal(){
        setTitle("Jogo TERMO - Usuário: " + usuarioLogado.getUsername());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 1000);
        setMinimumSize(new Dimension(600, 800));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        initComponents();    // Inicializa os componentes visuais
        addListeners();      // Adiciona os ouvintes de eventos

        addKeyListener(this);              // Permite captura de teclado físico
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);

        atualizarInformacoesUsuario();     // Atualiza as estatísticas do usuário
        atualizarInterfaceParaNovaPartida(); // Prepara a interface para uma nova partida
        atualizarCampoEntradaVisual(palavraAtualComum.toString()); // Atualiza a exibição da palavra digitada
        atualizarLetrasCorretasEErrosDisplay(); // Atualiza o display de letras corretas e incorretas

        setVisible(true); // Torna a janela visível
    }

    // Inicializa e organiza os componentes visuais da tela
    private void initComponents() {
        // Painel superior com estatísticas do usuário
        JPanel topPanel = new JPanel(new GridLayout(5, 2, 5, 5));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        lblTotalJogos = new JLabel("Total de Jogos: ");
        lblPartidasGanhas = new JLabel("Partidas Ganhas: ");
        lblPartidasPerdidas = new JLabel("Partidas Perdidas: ");
        lblSequenciaVitorias = new JLabel("Sequência Vitórias: ");
        lblMelhorSequencia = new JLabel("Melhor Sequência: ");
        lblTentativasRestantes = new JLabel("Tentativas Restantes: ");
        lblLetrasCorretas = new JLabel("Letras Corretas: ");
        lblLetrasErradas = new JLabel("Letras Erradas: ");

        topPanel.add(lblTotalJogos);
        topPanel.add(lblPartidasGanhas);
        topPanel.add(lblPartidasPerdidas);
        topPanel.add(lblSequenciaVitorias);
        topPanel.add(lblMelhorSequencia);
        topPanel.add(lblTentativasRestantes);
        topPanel.add(lblLetrasCorretas);
        topPanel.add(lblLetrasErradas);

        add(topPanel, BorderLayout.NORTH);

        // Painel central para exibir tentativas com scroll
        painelTentativas = new JPanel();
        painelTentativas.setLayout(new BoxLayout(painelTentativas, BoxLayout.Y_AXIS));
        painelTentativas.setBorder(BorderFactory.createEmptyBorder(10, 50, 10, 50));
        JScrollPane scrollPane = new JScrollPane(painelTentativas);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        add(scrollPane, BorderLayout.CENTER);

        // Painel inferior com campo de entrada e teclado virtual
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Painel visual para exibir letras digitadas
        JPanel painelCampoEntradaVisual = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        labelsCampoEntradaVisual = new JLabel[JogoTermo.TAMANHO_PALAVRA];
        for (int i = 0; i < JogoTermo.TAMANHO_PALAVRA; i++) {
            JLabel label = new JLabel("");
            label.setPreferredSize(new Dimension(60, 60));
            label.setOpaque(true);
            label.setBackground(Color.WHITE);
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setVerticalAlignment(SwingConstants.CENTER);
            label.setFont(new Font("Arial", Font.BOLD, 36));
            label.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
            labelsCampoEntradaVisual[i] = label;
            painelCampoEntradaVisual.add(label);
        }
        bottomPanel.add(painelCampoEntradaVisual, BorderLayout.NORTH);

        // Teclado virtual
        tecladoVirtual = new TecladoVirtual(this);
        tecladoVirtual.initTeclado();
        bottomPanel.add(tecladoVirtual, BorderLayout.CENTER);

        // Painel de botões
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        btnNovaPartida = new JButton("Nova Partida");
        btnSair = new JButton("Sair do Jogo");

        buttonPanel.add(btnNovaPartida);
        buttonPanel.add(btnSair);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    // Adiciona listeners aos botões da interface
    private void addListeners() {
        btnNovaPartida.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                iniciarNovaPartida();
            }
        });

        btnSair.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                sairDoJogo();
            }
        });
    }

        // TelaPrincipal.java
    private void iniciarNovaPartida() {
        boolean bancoEsgotado = jogoTermo.iniciarNovaPartida(); // Captura o status de retorno
        atualizarInterfaceParaNovaPartida();
        atualizarInformacoesUsuario();
    
        palavraAtualComum.setLength(0);
        atualizarCampoEntradaVisual(palavraAtualComum.toString());
        estadoDasLetrasDigitadas.clear();
        atualizarLetrasCorretasEErrosDisplay();
        tecladoVirtual.resetarTeclado();
    
        if (bancoEsgotado) {
            showCentralizedMessage(
                "Todas as palavras do banco foram utilizadas nesta sessão.\nO banco foi reiniciado e uma nova palavra foi selecionada.", 
                "Aviso", 
                JOptionPane.INFORMATION_MESSAGE
            );
        } else {
            JOptionPane.showMessageDialog(null, "Nova partida iniciada! Adivinhe a palavra de 5 letras.");
        }
        requestFocusInWindow();
    }

    // Finaliza o jogo e exibe estatísticas do usuário
    private void sairDoJogo() {
        gerenciadorUsuarios.atualizarEstatisticasUsuario(usuarioLogado);
        showCentralizedMessage(
            "Obrigado por jogar, " + usuarioLogado.getUsername() + "!\n" + usuarioLogado.toString(),
            "Estatísticas Finais",
            JOptionPane.INFORMATION_MESSAGE
        );
        System.exit(0);
    }

    // Atualiza os labels de informações do usuário
    private void atualizarInformacoesUsuario() {
        lblTotalJogos.setText("Total de Jogos: " + usuarioLogado.getTotalDeJogos());
        lblPartidasGanhas.setText("Partidas Ganhas: " + usuarioLogado.getPartidasGanhas());
        lblPartidasPerdidas.setText("Partidas Perdidas: " + usuarioLogado.getPartidasPerdidas());
        lblSequenciaVitorias.setText("Sequência Vitórias: " + usuarioLogado.getSequenciaVitoriasAtual());
        lblMelhorSequencia.setText("Melhor Sequência: " + usuarioLogado.getMelhorSequenciaVitorias());
        lblTentativasRestantes.setText("Tentativas Restantes: " + jogoTermo.getTentativasRestantes());
    }

    // Atualiza os paineis de tentativas para uma nova partida
    private void atualizarInterfaceParaNovaPartida() {
        painelTentativas.removeAll();
        paineisDasTentativas.clear();

        for (int i = 0; i < JogoTermo.NUM_TENTATIVAS_MAX; i++) {
            PainelTentativa pt = new PainelTentativa();
            pt.initPainel();
            paineisDasTentativas.add(pt);
            painelTentativas.add(pt);
        }
        painelTentativas.revalidate();
        painelTentativas.repaint();
        lblTentativasRestantes.setText("Tentativas Restantes: " + jogoTermo.getTentativasRestantes());
    }

    // Métodos do KeyListener para capturar teclado físico
    @Override
    public void keyTyped(KeyEvent e) {
        char keyChar = Character.toLowerCase(e.getKeyChar());
        if (keyChar >= 'a' && keyChar <= 'z') {
            adicionarLetraAoCampoComum(keyChar);
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int keyCode = e.getKeyCode();
        if (keyCode == KeyEvent.VK_BACK_SPACE) {
            removerUltimaLetraDoCampoComum();
        } else if (keyCode == KeyEvent.VK_ENTER) {
            submeterTentativa(palavraAtualComum.toString());
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        // Não utilizado neste jogo
    }

    // Manipulação da palavra digitada
    public void adicionarLetraAoCampoComum(char letra) {
        if (palavraAtualComum.length() < JogoTermo.TAMANHO_PALAVRA) {
            palavraAtualComum.append(Character.toLowerCase(letra));
            atualizarCampoEntradaVisual(palavraAtualComum.toString());
        }
    }

    public void removerUltimaLetraDoCampoComum() {
        if (palavraAtualComum.length() > 0) {
            palavraAtualComum.deleteCharAt(palavraAtualComum.length() - 1);
            atualizarCampoEntradaVisual(palavraAtualComum.toString());
        }
    }

    // Atualiza a exibição visual da palavra digitada
    private void atualizarCampoEntradaVisual(String palavra) {
        String palavraUpper = palavra.toUpperCase();
        for (int i = 0; i < JogoTermo.TAMANHO_PALAVRA; i++) {
            if (i < palavraUpper.length()) {
                labelsCampoEntradaVisual[i].setText(String.valueOf(palavraUpper.charAt(i)));
            } else {
                labelsCampoEntradaVisual[i].setText("");
            }
            labelsCampoEntradaVisual[i].setBackground(Color.WHITE);
        }
    }

    // Atualiza os labels de letras corretas e incorretas
    private void atualizarLetrasCorretasEErrosDisplay() {
        StringBuilder sbCorretas = new StringBuilder();
        StringBuilder sbErradas = new StringBuilder();
        Set<Character> letrasOrdenadas = new TreeSet<>(estadoDasLetrasDigitadas.keySet());

        for (char letra : letrasOrdenadas) {
            int estado = estadoDasLetrasDigitadas.get(letra);
            switch (estado) {
                case JogoTermo.FEEDBACK_CORRETA:
                case JogoTermo.FEEDBACK_POSICAO_ERRADA:
                    sbCorretas.append(Character.toUpperCase(letra)).append(" ");
                    break;
                case JogoTermo.FEEDBACK_AUSENTE:
                    sbErradas.append(Character.toUpperCase(letra)).append(" ");
                    break;
            }
        }
        lblLetrasCorretas.setText("Letras Corretas: " + sbCorretas.toString().trim());
        lblLetrasErradas.setText("Letras Incorretas: " + sbErradas.toString().trim());
    }

    // Submete uma tentativa de palavra, com validação
    public void submeterTentativa(String palavraTentada) {
        if (palavraTentada.length() != JogoTermo.TAMANHO_PALAVRA) {
            showCentralizedMessage("A palavra deve ter 5 letras!", "Erro", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (jogoTermo.getTentativasRestantes() <= 0) {
            showCentralizedMessage("A partida terminou! Inicie um novo jogo.", "Fim de Jogo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String palavraNormalizada = jogoTermo.normalizarPalavra(palavraTentada);
        if (!jogoTermo.getPalavrasDisponiveis().contains(palavraNormalizada)) {
            showCentralizedMessage("A palavra não existe no dicionário!\nPressione ENTER para continuar.", "Erro", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int[] feedback = jogoTermo.processarTentativa(palavraTentada);
        if (feedback == null) {
            showCentralizedMessage("Erro interno ao processar a palavra.", "Erro", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int tentativaAtualIndex = JogoTermo.NUM_TENTATIVAS_MAX - jogoTermo.getTentativasRestantes() - 1;
        if (tentativaAtualIndex >= 0 && tentativaAtualIndex < paineisDasTentativas.size()) {
            paineisDasTentativas.get(tentativaAtualIndex).setPalavra(palavraTentada);
            paineisDasTentativas.get(tentativaAtualIndex).atualizarCores(feedback);
        }

        for (int i = 0; i < JogoTermo.TAMANHO_PALAVRA; i++) {
            char letra = Character.toLowerCase(palavraTentada.charAt(i));
            int novoEstado = feedback[i];
            estadoDasLetrasDigitadas.put(letra, Math.max(estadoDasLetrasDigitadas.getOrDefault(letra, -1), novoEstado));
        }

        atualizarInformacoesUsuario();
        atualizarLetrasCorretasEErrosDisplay();
        tecladoVirtual.atualizarCoresTeclas(estadoDasLetrasDigitadas);

        palavraAtualComum.setLength(0);
        atualizarCampoEntradaVisual("");

        if (jogoTermo.isVitoria(palavraTentada)) {
            showCentralizedMessage("Parabéns! Você adivinhou a palavra!", "Vitória!", JOptionPane.INFORMATION_MESSAGE);
            gerenciadorUsuarios.atualizarEstatisticasUsuario(usuarioLogado);
            iniciarNovaPartida();
        } else if (jogoTermo.isFimDeJogo()) {
            showCentralizedMessage("Fim de Jogo! A palavra secreta era: " + jogoTermo.getPalavraSecreta().toUpperCase(), "Derrota!", JOptionPane.INFORMATION_MESSAGE);
            gerenciadorUsuarios.atualizarEstatisticasUsuario(usuarioLogado);
            iniciarNovaPartida();
        }
    }

    // Métodos auxiliares para o teclado virtual
    public void adicionarLetra(char letra) {
        adicionarLetraAoCampoComum(letra);
    }

    public void removerUltimaLetra() {
        removerUltimaLetraDoCampoComum();
    }

    public void processarEnter() {
        submeterTentativa(palavraAtualComum.toString());
    }

    // Exibe mensagens centralizadas usando JDialog
    private void showCentralizedMessage(String message, String title, int messageType) {
        JOptionPane optionPane = new JOptionPane(message, messageType);
        JDialog dialog = optionPane.createDialog(this, title);
        dialog.setModal(true);
        dialog.setLocationRelativeTo(null); // Centraliza na tela
        dialog.setVisible(true);
    }
}
