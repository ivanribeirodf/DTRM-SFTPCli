package DatoferumCli.config;

import java.io.File;

import org.apache.commons.configuration.ConfigurationException;
import org.apache.commons.configuration.PropertiesConfiguration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import DatoferumCli.model.SftpConfig;


/**
 * Classe responsável por carregar e gerenciar as configurações da aplicação
 * a partir de um arquivo de propriedades (application.properties).
 * Utiliza a biblioteca Apache Commons Configuration.
 * 
 * @author Anderson Silva
 * 
 */
public class AppConfig {
    private static final Logger logger = LoggerFactory.getLogger(AppConfig.class);
    private static final String DEFAULT_PROPERTIES_FILE = "application.properties";
    
    private PropertiesConfiguration config;
    private String configFile;
    
    /**
     * Construtor padrão que tenta carregar as configurações do arquivo
     * {@value #DEFAULT_PROPERTIES_FILE} no classpath.
     */
    public AppConfig() {
        this(DEFAULT_PROPERTIES_FILE);
    }
    
    /**
     * Construtor que carrega as configurações a partir do caminho de arquivo especificado.
     * @param configFile O caminho do arquivo de propriedades.
     * 
     * @author Anderson Silva
     * 
     */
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
    
    /**
     * Carrega e retorna um objeto {@link SftpConfig} com as configurações SFTP.
     * @return Um objeto SftpConfig preenchido.
     * 
     * @author Anderson Silva
     * 
     */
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
    
    /**
     * Retorna o modo de operação da aplicação (DOWNLOAD, UPLOAD ou BOTH).
     * O padrão é DOWNLOAD se não for especificado ou for inválido.
     * @return O modo de operação em letras maiúsculas.
     * 
     * @author Anderson Silva
     * 
     */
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
    
    /**
     * Retorna o diretório base local para operações de arquivo.
     * O padrão é /dados/workload.
     * @return O caminho do diretório base local.
     * 
     * @author Anderson Silva
     * 
     */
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
    
    /**
     * Retorna o diretório local de origem para arquivos a serem enviados (upload).
     * Se não especificado, usa o subdiretório 'upload' dentro do diretório base.
     * @return O caminho do diretório de upload.
     * 
     * @author Anderson Silva
     * 
     */
    public String getUploadSourceDirectory() {
        // Primeiro tenta a propriedade específica, depois usa um subdiretório do base
        String uploadDir = config.getString("local.uploadSourceDirectory");
        if (uploadDir == null || uploadDir.trim().isEmpty()) {
            uploadDir = getLocalBaseDirectory() + "/upload";
            logger.info("Usando diretório de upload padrão: {}", uploadDir);
        }
        return uploadDir;
    }
    
    /**
     * Retorna o número máximo de retentativas para operações de transferência.
     * O padrão é 3.
     * @return O número máximo de retentativas.
     * 
     * @author Anderson Silva
     * 
     */
    public int getMaxRetries() {
        int retries = config.getInt("local.maxRetries", 3);
        if (retries < 1) {
            logger.warn("Número de tentativas inválido: {}. Usando padrão: 3", retries);
            return 3;
        }
        return retries;
    }
    
    /**
     * Retorna o atraso em milissegundos entre as retentativas de transferência.
     * O padrão é 5000ms (5 segundos).
     * @return O atraso em milissegundos.
     * 
     * @author Anderson Silva
     * 
     */
    public int getRetryDelay() {
        int delay = config.getInt("local.retryDelay", 5000);
        if (delay < 1000) {
            logger.warn("Delay entre tentativas muito curto: {}ms. Usando padrão: 5000ms", delay);
            return 5000;
        }
        return delay;
    }
    
    /**
     * Verifica se a aplicação está configurada para uma execução diária (agendada).
     * @return true se for execução diária, false caso contrário.
     * 
     * @author Anderson Silva
     * 
     */
    public boolean isDailyExecution() {
        return config.getBoolean("app.dailyExecution", true);
    }
    
    /**
     * Retorna o horário de execução diária configurado.
     * @return O horário no formato HH:mm.
     * 
     * @author Anderson Silva
     * 
     */
    public String getExecutionTime() {
        return config.getString("app.executionTime", "06:00");
    }
    
    /**
     * Verifica se os logs diários devem ser mantidos.
     * @return true se os logs diários devem ser mantidos.
     * 
     * @author Anderson Silva
     * 
     */
    public boolean isKeepDailyLogs() {
        return config.getBoolean("local.keepDailyLogs", true);
    }
    
    /**
     * Verifica se a aplicação deve limpar arquivos antigos.
     * @return true se a limpeza estiver ativada.
     * 
     * @author Anderson Silva
     * 
     */
    public boolean isCleanupOldFiles() {
        return config.getBoolean("app.cleanupOldFiles", false);
    }
    
    /**
     * Retorna o número de dias após o qual os arquivos antigos devem ser limpos.
     * O padrão é 30 dias.
     * @return O número de dias.
     * 
     * @author Anderson Silva
     * 
     */
    public int getCleanupDays() {
        int days = config.getInt("app.cleanupDays", 30);
        if (days < 1) {
            return 30;
        }
        return days;
    }
    
    /**
     * Retorna o caminho do arquivo de configuração que foi carregado.
     * @return O caminho do arquivo de configuração.
     * 
     * @author Anderson Silva
     * 
     */
    public String getConfigFilePath() {
        return configFile;
    }
    
    /**
     * Método útil para debug - mostra todas as propriedades carregadas
     * 
     * @author Anderson Silva
     * 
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
