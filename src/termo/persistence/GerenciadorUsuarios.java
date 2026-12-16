package termo.persistence;

import java.io.*;
import java.util.HashMap;
import java.util.Map;
import termo.model.Usuario;

/**
 * Classe responsável por gerenciar os cadastros de usuários do jogo TERMO.
 * 
 * Funcionalidades:
 * - Cadastrar novos usuários.
 * - Autenticar logins de usuários existentes.
 * - Persistir dados dos usuários em arquivo.
 * 
 * Os usuários são armazenados em um mapa (Map) usando o nome de usuário
 * como chave para acesso rápido.
 */
public class GerenciadorUsuarios {
    private Map<String, Usuario> usuarios; // Mapa que armazena os usuários, chave = nome de usuário
    private String arquivoUsuarios = "data/usuarios.dat"; // Arquivo para salvar/carregar os dados dos usuários

    /**
     * Construtor do GerenciadorUsuarios.
     * Ao ser instanciado, tenta carregar os dados de usuários do arquivo.
     * Se o arquivo não existir ou houver erro, inicializa um mapa vazio.
     */
    public GerenciadorUsuarios() {
        usuarios = new HashMap<>();
        carregarUsuarios();
    }

    /**
     * Tenta cadastrar um novo usuário.
     * O nome de usuário é convertido para minúsculas para evitar duplicatas.
     *
     * @param username Nome do usuário a ser cadastrado
     * @param senha Senha do usuário
     * @return true se o cadastro foi bem-sucedido, false se o usuário já existe
     */
    public boolean cadastrarUsuario(String username, String senha) {
        String chave = username.toLowerCase();
        if (usuarios.containsKey(chave)) {
            return false; // Usuário já existe
        }
        Usuario novoUsuario = new Usuario(username, senha);
        usuarios.put(chave, novoUsuario);
        salvarUsuarios(); // Salva imediatamente após cadastro
        return true;
    }

    /**
     * Tenta autenticar um usuário usando nome de usuário e senha.
     *
     * @param username Nome do usuário
     * @param senha Senha fornecida
     * @return Objeto Usuario se login bem-sucedido; null caso contrário
     */
    public Usuario fazerLogin(String username, String senha) {
        Usuario usuario = usuarios.get(username.toLowerCase());
        if (usuario != null && usuario.verificarSenha(senha)) {
            return usuario;
        }
        return null; // Login falhou
    }

    /**
     * Salva o estado atual de todos os usuários em um arquivo.
     * Utiliza serialização para persistir o mapa completo.
     */
    public void salvarUsuarios() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(arquivoUsuarios))) {
            oos.writeObject(usuarios);
            System.out.println("Usuários salvos com sucesso.");
        } catch (IOException e) {
            System.err.println("Erro ao salvar usuários: " + e.getMessage());
        }
    }

    /**
     * Carrega os dados dos usuários de um arquivo para o mapa.
     * Utiliza desserialização de objetos.
     * 
     * Se o arquivo não existir, inicia com mapa vazio.
     * Em caso de erro de E/S ou classe não encontrada, exibe mensagem e reinicia mapa vazio.
     */
    @SuppressWarnings("unchecked") // Supressão do aviso de cast não verificado
    private void carregarUsuarios() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(arquivoUsuarios))) {
            usuarios = (Map<String, Usuario>) ois.readObject();
            System.out.println("Usuários carregados com sucesso.");
        } catch (FileNotFoundException e) {
            System.out.println("Arquivo de usuários não encontrado. Iniciando sem usuários.");
            usuarios = new HashMap<>();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Erro ao carregar usuários: " + e.getMessage());
            usuarios = new HashMap<>();
        }
    }

    /**
     * Atualiza as estatísticas de um usuário específico.
     * Na prática, apenas salva todos os usuários novamente para persistência.
     *
     * @param usuario Usuário cujas estatísticas foram alteradas
     */
    public void atualizarEstatisticasUsuario(Usuario usuario) {
        salvarUsuarios();
    }
}
