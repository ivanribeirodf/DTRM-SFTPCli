package DatoferumCli.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Serviço responsável por manipular operações de arquivo no sistema local,
 * como criação de diretórios e listagem de arquivos.
 * 
 * @author Anderson Silva
 * 
 */
public class FileService {
    private static final Logger logger = LoggerFactory.getLogger(FileService.class);
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");
    
    private final String baseDirectory;
    
    /**
     * Construtor.
     * @param baseDirectory O diretório base local onde as operações de arquivo serão realizadas.
     * 
     * @author Anderson Silva
     * 
     */
    public FileService(String baseDirectory) {
        this.baseDirectory = baseDirectory;
    }
    
    /**
     * Gera o caminho completo do diretório de download para a data atual.
     * O formato é [baseDirectory]/data-YYYY-MM-DD/arquivos.
     * @return O caminho do diretório de download diário.
     * 
     * @author Anderson Silva
     * 
     */
    public String getTodayDirectory() {
        String today = DATE_FORMAT.format(new Date());
        return baseDirectory + File.separator + "data-" + today + File.separator + "arquivos";
    }
    
    /**
     * Gera o caminho completo do diretório de upload padrão.
     * O formato é [baseDirectory]/upload.
     * @return O caminho do diretório de upload.
     * 
     * @author Anderson Silva
     * 
     */
    public String getUploadDirectory() {
        return baseDirectory + File.separator + "upload";
    }
    
    /**
     * Cria um diretório e todos os diretórios pais necessários, se ainda não existirem.
     * @param directoryPath O caminho do diretório a ser criado.
     * @return true se o diretório existe ou foi criado com sucesso, false em caso de erro.
     * 
     * @author Anderson Silva
     * 
     */
    public boolean createDirectoryIfNotExists(String directoryPath) {
        try {
            Path path = Paths.get(directoryPath);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
                logger.info("Diretório criado: {}", directoryPath);
                return true;
            }
            return true;
        } catch (Exception e) {
            logger.error("Erro ao criar diretório: {}", directoryPath, e);
            return false;
        }
    }
    
    /**
     * Lista e loga os arquivos que foram baixados para um diretório específico.
     * @param directory O diretório onde os arquivos baixados estão localizados.
     * 
     * @author Anderson Silva
     * 
     */
    public void listDownloadedFiles(String directory) {
        File dir = new File(directory);
        if (dir.exists() && dir.isDirectory()) {
            File[] files = dir.listFiles();
            if (files != null && files.length > 0) {
                logger.info("=== ARQUIVOS BAIXADOS ===");
                for (File file : files) {
                    logger.info("  {} ({} bytes)", file.getName(), file.length());
                }
                logger.info("Total: {} arquivos", files.length);
            } else {
                logger.info("Nenhum arquivo baixado");
            }
        }
    }
    
    /**
     * Lista e loga os arquivos disponíveis para upload em um diretório específico.
     * @param directory O diretório de origem para o upload.
     * 
     * @author Anderson Silva
     * 
     */
    public void listFilesForUpload(String directory) {
        File dir = new File(directory);
        if (dir.exists() && dir.isDirectory()) {
            File[] files = dir.listFiles();
            if (files != null && files.length > 0) {
                logger.info("=== ARQUIVOS PARA UPLOAD ===");
                for (File file : files) {
                    if (file.isFile()) {
                        logger.info("  {} ({} bytes)", file.getName(), file.length());
                    }
                }
                logger.info("Total: {} arquivos", files.length);
            } else {
                logger.info("Nenhum arquivo para upload");
            }
        } else {
            logger.warn("Diretório de upload não existe: {}", directory);
        }
    }
}