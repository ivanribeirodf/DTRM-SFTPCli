package DatoferumCli.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;

public class FileService {
    private static final Logger logger = LoggerFactory.getLogger(FileService.class);
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");
    
    private final String baseDirectory;
    
    public FileService(String baseDirectory) {
        this.baseDirectory = baseDirectory;
    }
    
    public String getTodayDirectory() {
        String today = DATE_FORMAT.format(new Date());
        return baseDirectory + File.separator + "data-" + today + File.separator + "arquivos";
    }
    
    public String getUploadDirectory() {
        return baseDirectory + File.separator + "upload";
    }
    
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