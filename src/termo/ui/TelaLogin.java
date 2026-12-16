package termo.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import termo.core.JogoTermo;
import termo.model.Usuario;
import termo.persistence.GerenciadorUsuarios;

// Tela de login do jogo TERMO.
// Permite que o usuário insira suas credenciais para acessar o jogo
// ou navegue para a tela de cadastro para criar uma nova conta.

public class TelaLogin extends JFrame {
    private static final long serialVersionUID = 1L;
    
    // Gerencia a autenticação e cadastro de usuários
    private transient GerenciadorUsuarios gerenciadorUsuarios;
    
    // Lista de palavras que será usada pelo jogo após o login
    private transient List<String> palavrasDoJogo;

    // Componentes da interface gráfica
    private JTextField txtUsername;       // Campo de entrada para o nome de usuário
    private JPasswordField txtSenha;      // Campo de entrada para a senha
    private JButton btnLogin;             // Botão para efetuar login
    private JButton btnCadastrar;         // Botão para navegar até a tela de cadastro

    // Construtor da TelaLogin
    public TelaLogin(GerenciadorUsuarios gerenciadorUsuarios, List<String> palavrasDoJogo) {
        this.gerenciadorUsuarios = gerenciadorUsuarios;
        this.palavrasDoJogo = palavrasDoJogo;
    }

    // Inicializa a interface da tela de login
    public void initTelaLogin(){
        setTitle("Login - Jogo TERMO");                  // Define o título da janela
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);  // Fecha a aplicação ao fechar a janela
        setSize(500, 260);                               // Define o tamanho da janela
        setLocationRelativeTo(null);                     // Centraliza a janela na tela
        setLayout(new BorderLayout(10, 10));            // Layout principal com espaçamento

        initComponents();   // Inicializa os componentes visuais
        addListeners();     // Adiciona os ouvintes de eventos aos botões

        setVisible(true);   // Torna a janela visível
    }

    // Inicializa e organiza os componentes visuais da tela de login
    private void initComponents() {
        // Painel para o formulário de usuário e senha
        JPanel panelForm = new JPanel(new GridLayout(2, 2, 50, 50)); // 2 linhas, 2 colunas, com espaçamento
        panelForm.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20)); // Margem interna

        // Campo de usuário
        panelForm.add(new JLabel("Usuário:"));
        txtUsername = new JTextField(10);
        panelForm.add(txtUsername);

        // Campo de senha
        panelForm.add(new JLabel("Senha:"));
        txtSenha = new JPasswordField(10);
        panelForm.add(txtSenha);

        add(panelForm, BorderLayout.CENTER); // Adiciona o painel do formulário ao centro

        // Painel para os botões de ação (Login e Cadastrar)
        JPanel panelButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        btnLogin = new JButton("Login");
        btnCadastrar = new JButton("Cadastrar");

        panelButtons.add(btnLogin);
        panelButtons.add(btnCadastrar);

        add(panelButtons, BorderLayout.SOUTH); // Adiciona o painel de botões na parte inferior
    }

    // Adiciona ActionListeners aos botões
    private void addListeners() {
        // Listener para o botão de Login
        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Obtém os dados dos campos de texto
                String username = txtUsername.getText().trim();
                String senha = new String(txtSenha.getPassword());

                // Validação simples de campos vazios
                if (username.isEmpty() || senha.isEmpty()) {
                    JOptionPane.showMessageDialog(TelaLogin.this, 
                        "Preencha todos os campos.", "Erro de Login", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // Tenta autenticar o usuário
                Usuario usuarioLogado = gerenciadorUsuarios.fazerLogin(username, senha);
                if (usuarioLogado != null) {
                    // Login bem-sucedido
                    JOptionPane.showMessageDialog(TelaLogin.this, 
                        "Bem-vindo, " + usuarioLogado.getUsername() + "!", 
                        "Login Bem-Sucedido", JOptionPane.INFORMATION_MESSAGE);
                    abrirTelaPrincipal(usuarioLogado); // Abre a tela principal do jogo
                    dispose(); // Fecha a tela de login
                } else {
                    // Login falhou
                    JOptionPane.showMessageDialog(TelaLogin.this, 
                        "Usuário ou senha inválidos.", "Erro de Login", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // Listener para o botão de Cadastrar
        btnCadastrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirTelaCadastro(); // Abre a tela de cadastro
                // Esta tela de login permanece aberta em segundo plano
            }
        });
    }

    // Abre a TelaPrincipal do jogo, passando o usuário logado
    private void abrirTelaPrincipal(Usuario usuarioLogado) {
        JogoTermo jogoTermo = new JogoTermo(palavrasDoJogo, usuarioLogado); // Cria a lógica do jogo
        jogoTermo.iniciarNovaPartida();
        TelaPrincipal telaPrincipal = new TelaPrincipal(jogoTermo, gerenciadorUsuarios, usuarioLogado);
        telaPrincipal.initTelaPrincipal(); // Inicializa a tela principal
    }

    // Abre a TelaCadastro para criar um novo usuário
    private void abrirTelaCadastro() {
        TelaCadastro telaCadastro = new TelaCadastro(gerenciadorUsuarios, this);
        telaCadastro.initTelaCadastro();
    }
}
