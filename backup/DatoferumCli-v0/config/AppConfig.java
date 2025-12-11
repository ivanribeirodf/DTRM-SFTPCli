package DatoferumCli.config;

import java.io.File;

import org.apache.commons.configuration.ConfigurationException;
import org.apache.commons.configuration.PropertiesConfiguration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import DatoferumCli.model.SftpConfig;


public class AppConfig {
    private static final Logger logger = LoggerFactory.getLogger(AppConfig.class);
    private static final String DEFAULT_PROPERTIES_FILE = "application.properties";
    
    private PropertiesConfiguration config;
    private String configFile;
    
    public AppConfig() {
        this(DEFAULT_PROPERTIES_FILE);
    }
    
    public AppConfig(String configFile) {
        this.configFile = configFile;
        loadConfiguration();
    }
    
    private void loadConfiguration() {
        try {
            File configFile = new File(this.configFile);
            
            if (configFile.exists()) {
                // Usar arquivo específico do filesystem
                config = new PropertiesConfiguration(configFile);
                logger.info("Configurações carregadas do arquivo: {}", configFile.getAbsolutePath());
            } else {
                // Tentar carregar do classpath
                config = new PropertiesConfiguration(this.configFile);
                logger.info("Configurações carregadas do classpath: {}", this.configFile);
            }
            
        } catch (ConfigurationException e) {
            logger.error("Erro ao carregar arquivo de configuração: {}", this.configFile, e);
            throw new RuntimeException("Não foi possível carregar as configurações de: " + this.configFile, e);
        }
    }
    
    public SftpConfig getSftpConfig() {
        SftpConfig sftpConfig = new SftpConfig();
        
        // Configurações básicas do SFTP
        sftpConfig.setHost(config.getString("sftp.host"));
        sftpConfig.setPort(config.getInt("sftp.port", 22));
        sftpConfig.setUsername(config.getString("sftp.username"));
        sftpConfig.setPassword(config.getString("sftp.password"));
        sftpConfig.setRemoteDirectory(config.getString("sftp.remoteDirectory", "/"));
        sftpConfig.setSessionTimeout(config.getInt("sftp.sessionTimeout", 30000));
        sftpConfig.setChannelTimeout(config.getInt("sftp.channelTimeout", 30000));
        
        // Configurações de upload
        sftpConfig.setUploadRemoteDirectory(config.getString("upload.remoteTargetDirectory", "/upload"));
        sftpConfig.setUploadFilePattern(config.getString("upload.filePattern", "*.*"));
        sftpConfig.setDeleteAfterUpload(config.getBoolean("upload.deleteAfterUpload", false));
        sftpConfig.setBackupBeforeUpload(config.getBoolean("upload.backupBeforeUpload", true));
        sftpConfig.setBackupDirectory(config.getString("upload.backupDirectory", 
            config.getString("local.baseDirectory", "/dados/workload") + "/backup"));
        
        logger.debug("Configuração SFTP carregada - Host: {}, Usuário: {}, Porta: {}", 
                   sftpConfig.getHost(), sftpConfig.getUsername(), sftpConfig.getPort());
        
        return sftpConfig;
    }
    
    public String getAppMode() {
        String mode = config.getString("app.mode", "DOWNLOAD");
        // Validar modo
        if (!mode.equalsIgnoreCase("DOWNLOAD") && 
            !mode.equalsIgnoreCase("UPLOAD") && 
            !mode.equalsIgnoreCase("BOTH")) {
            logger.warn("Modo de aplicação inválido: {}. Usando padrão: DOWNLOAD", mode);
            return "DOWNLOAD";
        }
        return mode.toUpperCase();
    }
    
    public String getLocalBaseDirectory() {
        String baseDir = config.getString("local.baseDirectory", "/dados/workload");
        
        // Garantir que o diretório base existe
        File baseDirFile = new File(baseDir);
        if (!baseDirFile.exists()) {
            logger.warn("Diretório base não existe: {}", baseDir);
            // Não criamos aqui, deixamos para o FileService
        }
        
        return baseDir;
    }
    
    public String getUploadSourceDirectory() {
        // Primeiro tenta a propriedade específica, depois usa um subdiretório do base
        String uploadDir = config.getString("local.uploadSourceDirectory");
        if (uploadDir == null || uploadDir.trim().isEmpty()) {
            uploadDir = getLocalBaseDirectory() + "/upload";
            logger.info("Usando diretório de upload padrão: {}", uploadDir);
        }
        return uploadDir;
    }
    
    public int getMaxRetries() {
        int retries = config.getInt("local.maxRetries", 3);
        if (retries < 1) {
            logger.warn("Número de tentativas inválido: {}. Usando padrão: 3", retries);
            return 3;
        }
        return retries;
    }
    
    public int getRetryDelay() {
        int delay = config.getInt("local.retryDelay", 5000);
        if (delay < 1000) {
            logger.warn("Delay entre tentativas muito curto: {}ms. Usando padrão: 5000ms", delay);
            return 5000;
        }
        return delay;
    }
    
    public boolean isDailyExecution() {
        return config.getBoolean("app.dailyExecution", true);
    }
    
    public String getExecutionTime() {
        return config.getString("app.executionTime", "06:00");
    }
    
    public boolean isKeepDailyLogs() {
        return config.getBoolean("local.keepDailyLogs", true);
    }
    
    public boolean isCleanupOldFiles() {
        return config.getBoolean("app.cleanupOldFiles", false);
    }
    
    public int getCleanupDays() {
        int days = config.getInt("app.cleanupDays", 30);
        if (days < 1) {
            return 30;
        }
        return days;
    }
    
    public String getConfigFilePath() {
        return configFile;
    }
    
    /**
     * Método útil para debug - mostra todas as propriedades carregadas
     */
    public void logAllProperties() {
        if (logger.isDebugEnabled()) {
            logger.debug("=== PROPRIEDADES CARREGADAS ===");
            config.getKeys().forEachRemaining(key -> {
                if (!key.contains("password")) { // Não logar senhas
                    logger.debug("  {} = {}", key, config.getProperty(key));
                }
            });
            logger.debug("=================================");
        }
    }
}
