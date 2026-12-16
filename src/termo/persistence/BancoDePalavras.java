package termo.persistence;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe responsável por gerenciar o carregamento das palavras do jogo
 * a partir de um arquivo de texto.
 * Cada palavra deve ter exatamente 5 letras.
 */
public class BancoDePalavras {

    /**
     * Carrega palavras de um arquivo de texto.
     * Cada linha do arquivo deve conter uma palavra de 5 letras.
     * Palavras com tamanho diferente de 5 são ignoradas com aviso.
     *
     * @param caminhoArquivo Caminho do arquivo de texto contendo as palavras.
     * @return Lista de palavras válidas carregadas do arquivo.
     * @throws IOException Caso o arquivo não seja encontrado ou não contenha palavras válidas.
     */
    public static List<String> carregarPalavras(String caminhoArquivo) throws IOException {
        List<String> palavras = new ArrayList<>();
        
        // Usa try-with-resources para garantir que o BufferedReader seja fechado automaticamente
        try (BufferedReader reader = new BufferedReader(new FileReader(caminhoArquivo))) {
            String linha;
            while ((linha = reader.readLine()) != null) {
                // Remove espaços em branco das extremidades e normaliza a palavra
                String palavraNormalizada = normalizarPalavra(linha.trim());
                
                // Adiciona à lista apenas se tiver exatamente 5 letras
                if (palavraNormalizada.length() == 5) {
                    palavras.add(palavraNormalizada);
                } else {
                    // Exibe aviso se a palavra não tiver 5 letras
                    System.err.println("Aviso: A palavra '" + linha + "' no arquivo não tem 5 letras e foi ignorada.");
                }
            }
        }
        
        // Verifica se alguma palavra válida foi carregada
        if (palavras.isEmpty()) {
            throw new IOException("Nenhuma palavra válida foi carregada do arquivo: " + caminhoArquivo);
        }
        
        return palavras;
    }

    /**
     * Normaliza uma palavra, removendo acentos e convertendo para minúsculas.
     * Isso garante que a comparação de palavras no jogo seja consistente,
     * independentemente de o jogador digitar letras com ou sem acento.
     *
     * @param palavra Palavra original a ser normalizada.
     * @return Palavra normalizada em minúsculas e sem acentos.
     */
    private static String normalizarPalavra(String palavra) {
        // Substitui caracteres acentuados por suas versões sem acento
        // 'ç' é considerado letra normal no jogo
        String normalizada = palavra.toLowerCase()
                .replace('á', 'a').replace('à', 'a').replace('ã', 'a').replace('â', 'a')
                .replace('é', 'e').replace('ê', 'e')
                .replace('í', 'i')
                .replace('ó', 'o').replace('ô', 'o').replace('õ', 'o')
                .replace('ú', 'u')
                .replace('ç', 'c');
        return normalizada;
    }
}
