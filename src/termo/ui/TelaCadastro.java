package termo.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import termo.persistence.GerenciadorUsuarios;

// Tela de cadastro de usuário para o jogo.
// Permite que novos usuários criem uma conta fornecendo nome de usuário e senha.
public class TelaCadastro extends JDialog {
    private static final long serialVersionUID = 1L;

    // Gerenciador responsável pela lógica de cadastro de usuários
    private transient GerenciadorUsuarios gerenciadorUsuarios;

    // Referência para a tela de login, para retorno após cadastro ou cancelamento
    private TelaLogin telaLogin;

    // Componentes da interface gráfica
    private JTextField txtUsername;           // Campo para inserir o nome de usuário
    private JPasswordField txtSenha;          // Campo para inserir a senha
    private JPasswordField txtConfirmarSenha; // Campo para confirmar a senha
    private JButton btnCadastrar;             // Botão para efetuar o cadastro
    private JButton btnVoltar;                // Botão para voltar à tela de login

    // Construtor da TelaCadastro
    // Define o diálogo como modal, com título e janela pai
    public TelaCadastro(GerenciadorUsuarios gerenciadorUsuarios, TelaLogin telaLogin) {
        super(telaLogin, "Cadastro de Usuário", true); // Modal
        this.gerenciadorUsuarios = gerenciadorUsuarios;
        this.telaLogin = telaLogin;
    }

    // Inicializa a tela de cadastro: tamanho, layout e visibilidade
    public void initTelaCadastro(){
        setSize(400, 300); // Define tamanho da janela
        setLocationRelativeTo(telaLogin); // Centraliza em relação à tela de login
        setLayout(new BorderLayout(10, 10)); // Layout principal

        initComponents(); // Cria os componentes visuais
        addListeners();   // Adiciona os listeners aos botões

        setVisible(true); // Torna a janela visível
    }

    // Inicializa e organiza os componentes da interface gráfica
    private void initComponents() {
        // Painel de formulário com campos: Usuário, Senha e Confirmar Senha
        JPanel panelForm = new JPanel(new GridLayout(3, 2, 10, 10));
        panelForm.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20)); // Margem interna

        panelForm.add(new JLabel("Usuário:"));
        txtUsername = new JTextField(15);
        panelForm.add(txtUsername);

        panelForm.add(new JLabel("Senha:"));
        txtSenha = new JPasswordField(15);
        panelForm.add(txtSenha);

        panelForm.add(new JLabel("Confirmar Senha:"));
        txtConfirmarSenha = new JPasswordField(15);
        panelForm.add(txtConfirmarSenha);

        add(panelForm, BorderLayout.CENTER); // Adiciona formulário ao centro

        // Painel de botões: Cadastrar e Voltar
        JPanel panelButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        btnCadastrar = new JButton("Cadastrar");
        btnVoltar = new JButton("Voltar ao Login");

        panelButtons.add(btnCadastrar);
        panelButtons.add(btnVoltar);

        add(panelButtons, BorderLayout.SOUTH); // Adiciona painel de botões na parte inferior
    }

    // Adiciona ActionListeners aos botões da tela
    private void addListeners() {
        // Botão Cadastrar
        btnCadastrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = txtUsername.getText().trim();       // Nome de usuário
                String senha = new String(txtSenha.getPassword());   // Senha
                String confirmarSenha = new String(txtConfirmarSenha.getPassword()); // Confirmação

                // Valida campos vazios
                if (username.isEmpty() || senha.isEmpty() || confirmarSenha.isEmpty()) {
                    JOptionPane.showMessageDialog(TelaCadastro.this,
                            "Preencha todos os campos.",
                            "Erro de Cadastro",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // Valida correspondência de senhas
                if (!senha.equals(confirmarSenha)) {
                    JOptionPane.showMessageDialog(TelaCadastro.this,
                            "As senhas não coincidem.",
                            "Erro de Cadastro",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // Tenta cadastrar usuário
                if (gerenciadorUsuarios.cadastrarUsuario(username, senha)) {
                    JOptionPane.showMessageDialog(TelaCadastro.this,
                            "Usuário '" + username + "' cadastrado com sucesso!",
                            "Cadastro Realizado",
                            JOptionPane.INFORMATION_MESSAGE);
                    dispose(); // Fecha a tela de cadastro ao concluir
                } else {
                    // Usuário já existe
                    JOptionPane.showMessageDialog(TelaCadastro.this,
                            "Nome de usuário já existe. Escolha outro.",
                            "Erro de Cadastro",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // Botão Voltar
        btnVoltar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose(); // Fecha a tela de cadastro e retorna à tela de login
            }
        });
    }
}
