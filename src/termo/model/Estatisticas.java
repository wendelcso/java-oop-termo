package termo.model;

import java.io.*;

/**
 * Classe responsável por gerenciar e armazenar as estatísticas do jogador
 * para o jogo TERMO.
 * 
 * As estatísticas incluem:
 * - total de jogos jogados
 * - partidas ganhas
 * - partidas perdidas
 * 
 * A classe suporta persistência de dados em arquivo, permitindo que as
 * estatísticas sejam mantidas entre execuções do jogo.
 */
public class Estatisticas {
    private int totalDeJogos;
    private int partidasGanhas;
    private int partidasPerdidas;
    private String nomeArquivoEstatisticas = "data/estatisticas.dat"; // Arquivo de persistência das estatísticas

    /**
     * Construtor padrão.
     * Tenta carregar as estatísticas existentes do arquivo. 
     * Se o arquivo não existir ou ocorrer erro, inicializa as estatísticas com zero.
     *
     * @param totalDeJogos     Inicialização opcional (não usada se houver arquivo)
     * @param partidasGanhas   Inicialização opcional (não usada se houver arquivo)
     * @param partidasPerdidas Inicialização opcional (não usada se houver arquivo)
     */
    public Estatisticas(int totalDeJogos, int partidasGanhas, int partidasPerdidas) { 
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(nomeArquivoEstatisticas))) {
            // Lê estatísticas previamente salvas
            this.totalDeJogos = ois.readInt();
            this.partidasGanhas = ois.readInt();
            this.partidasPerdidas = ois.readInt();
            System.out.println("Estatísticas carregadas com sucesso.");
        } catch (FileNotFoundException e) {
            System.out.println("Arquivo de estatísticas não encontrado. Inicializando novas estatísticas.");
            // Inicializa estatísticas com zero se arquivo não existir
            this.totalDeJogos = 0;
            this.partidasGanhas = 0;
            this.partidasPerdidas = 0;
        } catch (IOException e) {
            System.err.println("Erro ao carregar estatísticas: " + e.getMessage());
            // Evita estado inconsistente em caso de erro
            this.totalDeJogos = 0;
            this.partidasGanhas = 0;
            this.partidasPerdidas = 0;
        }
    }
    
    /**
     * Incrementa o total de jogos jogados e salva imediatamente.
     */
    public void incrementarTotalDeJogos() {
        this.totalDeJogos++;
        salvarDados();
    }

    /**
     * Incrementa o total de partidas ganhas e salva imediatamente.
     */
    public void incrementarPartidasGanhas() {
        this.partidasGanhas++;
        salvarDados();
    }

    /**
     * Incrementa o total de partidas perdidas e salva imediatamente.
     */
    public void incrementarPartidasPerdidas() {
        this.partidasPerdidas++;
        salvarDados();
    }

    /**
     * Retorna o total de jogos jogados.
     *
     * @return Total de jogos
     */
    public int getTotalDeJogos() {
        return totalDeJogos;
    }

    /**
     * Retorna o total de partidas ganhas.
     *
     * @return Partidas ganhas
     */
    public int getPartidasGanhas() {
        return partidasGanhas;
    }
    
    /**
     * Retorna o total de partidas perdidas.
     *
     * @return Partidas perdidas
     */
    public int getPartidasPerdidas() {
        return partidasPerdidas;
    }

    /**
     * Salva as estatísticas atuais em um arquivo.
     * Em caso de erro, exibe mensagem de erro no console.
     */
    public void salvarDados() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(nomeArquivoEstatisticas))) {
            oos.writeInt(totalDeJogos);
            oos.writeInt(partidasGanhas);
            oos.writeInt(partidasPerdidas);
            System.out.println("Estatísticas salvas com sucesso.");
        } catch (IOException e) {
            System.err.println("Erro ao salvar estatísticas: " + e.getMessage());
        }
    }

    /**
     * Retorna uma representação em String das estatísticas do jogador.
     *
     * @return Estatísticas formatadas como texto
     */
    @Override
    public String toString() {
        return "Estatísticas do Jogador:\n" +
               "Total de Jogos: " + totalDeJogos + "\n" +
               "Partidas Ganhas: " + partidasGanhas + "\n" +
               "Partidas Perdidas: " + partidasPerdidas;
    }
}
