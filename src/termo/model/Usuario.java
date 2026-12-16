package termo.model;

import java.io.Serializable;

//Representa um usuário do jogo, contendo suas credenciais de login
//e todas as suas estatísticas de jogo.
//Implementa a interface Serializable para que objetos Usuario possam ser
//facilmente gravados e lidos de arquivos.

public class Usuario implements Serializable {
    // serialVersionUID é usado para controle de versão durante a serialização/desserialização.
    private static final long serialVersionUID = 1L; 

    private String username;
    private String senha; 
    private int totalDeJogos;
    private int partidasGanhas;
    private int partidasPerdidas;
    private int sequenciaVitoriasAtual; // Sequência consecutiva de vitórias
    private int melhorSequenciaVitorias; // A maior sequência de vitórias já alcançada

    //Construtor para criar um novo objeto Usuario.
    //Todas as estatísticas são inicializadas em zero. 
    public Usuario(String username, String senha) {
        this.username = username;
        this.senha = senha;
        this.totalDeJogos = 0;
        this.partidasGanhas = 0;
        this.partidasPerdidas = 0;
        this.sequenciaVitoriasAtual = 0;
        this.melhorSequenciaVitorias = 0;
    }

    //Métodos Getters para acessar os atributos do usuário 

    //Retorna o nome de usuário deste usuário.
    public String getUsername() {
        return username;
    }

    //Retorna a senha deste usuário.
    public String getSenha() {
        return senha;
    }

    //Retorna o número total de jogos que este usuário participou.
    public int getTotalDeJogos() {
        return totalDeJogos;
    }

    //Retorna o número de partidas que este usuário ganhou.
    public int getPartidasGanhas() {
        return partidasGanhas;
    }

    //Retorna o número de partidas que este usuário perdeu.
    public int getPartidasPerdidas() {
        return partidasPerdidas;
    }

    //Retorna a sequência atual de vitórias consecutivas deste usuário.
    public int getSequenciaVitoriasAtual() {
        return sequenciaVitoriasAtual;
    }

    //Retorna a melhor sequência de vitórias consecutivas já alcançada por este usuário.
    public int getMelhorSequenciaVitorias() {
        return melhorSequenciaVitorias;
    }

    //Métodos para Atualizar as Estatísticas do Usuário

    //Incrementa o contador total de jogos para este usuário.
    //Deve ser chamado no início de cada nova partida.
    public void incrementarTotalDeJogos() {
        this.totalDeJogos++;
    }

    //Registra uma vitória para este usuário.
    //Incrementa as partidas ganhas, a sequência de vitórias atual
    //e atualiza a melhor sequência de vitórias se a atual for maior.
    
    public void registrarVitoria() {
        this.partidasGanhas++;
        this.sequenciaVitoriasAtual++;
        if (this.sequenciaVitoriasAtual > this.melhorSequenciaVitorias) {
            this.melhorSequenciaVitorias = this.sequenciaVitoriasAtual;
        }
    }

    //Registra uma derrota para este usuário.
    //Incrementa as partidas perdidas e reseta a sequência de vitórias atual para zero.
    
    public void registrarDerrota() {
        this.partidasPerdidas++;
        this.sequenciaVitoriasAtual = 0; // Uma derrota zera a sequência de vitórias
    }

    //Verifica se a senha fornecida corresponde à senha deste usuário.
    public boolean verificarSenha(String senhaFornecida) {
        return this.senha.equals(senhaFornecida);
    }

    //Fornece uma representação em String das estatísticas do usuário.
    //Útil para exibir informações na interface gráfica ou para depuração.
    @Override
    public String toString() {
        return "Usuário: " + username + "\n" +
               "Total de Jogos: " + totalDeJogos + "\n" +
               "Partidas Ganhas: " + partidasGanhas + "\n" +
               "Partidas Perdidas: " + partidasPerdidas + "\n" +
               "Sequência de Vitórias Atual: " + sequenciaVitoriasAtual + "\n" +
               "Melhor Sequência de Vitórias: " + melhorSequenciaVitorias;
    }
}
