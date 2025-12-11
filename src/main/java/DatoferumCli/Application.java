package DatoferumCli;

import DatoferumCli.config.AppConfig;
import DatoferumCli.model.SftpConfig;
import DatoferumCli.service.SftpService;
import DatoferumCli.service.FileService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;

/**
 * Ponto de entrada principal para a aplicação SFTP Downloader/Uploader.
 * Esta aplicação de linha de comando gerencia a transferência de arquivos
 * via SFTP (Secure File Transfer Protocol) com base em um arquivo de configuração.
 * 
 * @author Anderson Silva
 * 
 */
public class Application {
	    private static final Logger logger = LoggerFactory.getLogger(Application.class);
	    
	/**
     * Inicia a execução da aplicação.
     * @param args Argumentos da linha de comando, onde o primeiro pode ser o caminho
     *             para o arquivo de configuração.
     */
    public static void main(String[] args) {
	        logger.info("=== INICIANDO APLICAÇÃO SFTP DOWNLOADER/UPLOADER ===");
	        
	        try {
	            // Verificar se o usuário pediu ajuda
	            if (args.length > 0 && ("--help".equals(args[0]) || "-h".equals(args[0]))) {
	                showHelp();
	                return;
	            }
	            
	            // Obter o caminho do arquivo de configuração
	            String configFilePath = getConfigFilePath(args);
	            logger.info("Arquivo de configuração: {}", configFilePath);
	            
	            // Validar se o arquivo existe
	            if (!configFileExists(configFilePath)) {
	                logger.error("Arquivo de configuração não encontrado: {}", configFilePath);
	                System.out.println("ERRO: Arquivo de configuração não encontrado: " + configFilePath);
	                showHelp();
	                System.exit(1);
	            }
	            
	            // Carregar configurações
	            AppConfig appConfig = new AppConfig(configFilePath);
	            SftpConfig sftpConfig = appConfig.getSftpConfig();
	            String appMode = appConfig.getAppMode();
	            
	            logger.info("Modo de operação: {}", appMode);
	            logger.info("Host SFTP: {}", sftpConfig.getHost());
	            logger.info("Usuário: {}", sftpConfig.getUsername());
	            logger.info("Diretório remoto (download): {}", sftpConfig.getRemoteDirectory());
	            logger.info("Diretório remoto (upload): {}", sftpConfig.getUploadRemoteDirectory());
	            
	            // Inicializar serviços
	            FileService fileService = new FileService(appConfig.getLocalBaseDirectory());
	            SftpService sftpService = new SftpService(sftpConfig);
	            
	            // Executar operações conforme o modo configurado
	            boolean downloadSuccess = true;
	            boolean uploadSuccess = true;
	            
	            // Executar DOWNLOAD se configurado
	            if ("DOWNLOAD".equalsIgnoreCase(appMode) || "BOTH".equalsIgnoreCase(appMode)) {
	                downloadSuccess = executeDownload(fileService, sftpService, appConfig);
	            } else {
	                logger.info("Modo DOWNLOAD desativado pela configuração");
	            }
	            
	            // Executar UPLOAD se configurado
	            if ("UPLOAD".equalsIgnoreCase(appMode) || "BOTH".equalsIgnoreCase(appMode)) {
	                uploadSuccess = executeUpload(fileService, sftpService, appConfig);
	            } else {
	                logger.info("Modo UPLOAD desativado pela configuração");
	            }
	            
	            // Verificar resultados
	            if (downloadSuccess && uploadSuccess) {
	                logger.info("=== TODAS AS OPERAÇÕES CONCLUÍDAS COM SUCESSO ===");
	            } else {
	                logger.error("=== ALGUMA OPERAÇÃO FALHOU ===");
	                if (!downloadSuccess) {
	                    logger.error(" - Operação de DOWNLOAD falhou");
	                }
	                if (!uploadSuccess) {
	                    logger.error(" - Operação de UPLOAD falhou");
	                }
	                System.exit(1);
	            }
	            
	        } catch (Exception e) {
	            logger.error("Erro fatal na aplicação", e);
	            System.out.println("ERRO: " + e.getMessage());
	            System.exit(1);
	        }
	        
	        logger.info("=== APLICAÇÃO FINALIZADA ===");
	    }
	    
/**
     * Executa a operação de DOWNLOAD.
     * @param fileService Serviço para manipulação de arquivos locais.
     * @param sftpService Serviço para comunicação SFTP.
     * @param appConfig Configurações da aplicação.
     * @return true se o download foi concluído com sucesso, false caso contrário.
     * 
     * @author Anderson Silva
     * 
     */
    private static boolean executeDownload(FileService fileService, SftpService sftpService, AppConfig appConfig) {
	        logger.info("=== INICIANDO OPERAÇÃO DE DOWNLOAD ===");
	        
	        try {
	            // Obter diretório local para hoje
	            String todayDirectory = fileService.getTodayDirectory();
	            logger.info("Diretório local para download: {}", todayDirectory);
	            
	            // Criar diretório se não existir
	            if (!fileService.createDirectoryIfNotExists(todayDirectory)) {
	                logger.error("Falha ao criar diretório local: {}", todayDirectory);
	                return false;
	            }
	            
	            // Listar arquivos disponíveis no servidor remoto
	            logger.info("Listando arquivos disponíveis no servidor SFTP...");
	            sftpService.listRemoteFiles();
	            
	            // Fazer download dos arquivos
	            boolean downloadSuccess = sftpService.downloadFiles(todayDirectory, appConfig.getMaxRetries());
	            
	            if (downloadSuccess) {
	                // Listar arquivos baixados
	                logger.info("Download concluído com sucesso!");
	                fileService.listDownloadedFiles(todayDirectory);
	            } else {
	                logger.error("Falha no download dos arquivos");
	            }
	            
	            return downloadSuccess;
	            
	        } catch (Exception e) {
	            logger.error("Erro durante a operação de download", e);
	            return false;
	        }
	    }
	    
    /**
     * Executa a operação de UPLOAD.
     * @param fileService Serviço para manipulação de arquivos locais.
     * @param sftpService Serviço para comunicação SFTP.
     * @param appConfig Configurações da aplicação.
     * @return true se o upload foi concluído com sucesso, false caso contrário.
     * 
     * @author Anderson Silva
     * 
     */
    private static boolean executeUpload(FileService fileService, SftpService sftpService, AppConfig appConfig) {
	        logger.info("=== INICIANDO OPERAÇÃO DE UPLOAD ===");
	        
	        try {
	            // Obter diretório local de origem para upload
	            String uploadSourceDirectory = appConfig.getUploadSourceDirectory();
	            logger.info("Diretório local para upload: {}", uploadSourceDirectory);
	            
	            // Verificar se o diretório de upload existe
	            File uploadDir = new File(uploadSourceDirectory);
	            if (!uploadDir.exists() || !uploadDir.isDirectory()) {
	                logger.error("Diretório de upload não existe: {}", uploadSourceDirectory);
	                return false;
	            }
	            
	            // Listar arquivos disponíveis para upload
	            fileService.listFilesForUpload(uploadSourceDirectory);
	            
	            // Fazer upload dos arquivos
	            boolean uploadSuccess = sftpService.uploadFiles(
	                uploadSourceDirectory, 
	                sftpService.getConfig().getUploadFilePattern(), 
	                appConfig.getMaxRetries()
	            );
	            
	            if (uploadSuccess) {
	                logger.info("Upload concluído com sucesso!");
	            } else {
	                logger.error("Falha no upload dos arquivos");
	            }
	            
	            return uploadSuccess;
	            
	        } catch (Exception e) {
	            logger.error("Erro durante a operação de upload", e);
	            return false;
	        }
	    }
	    
/**
     * Determina o caminho do arquivo de configuração seguindo a ordem de prioridade:
     * 1. Argumento da linha de comando
     * 2. Variável de ambiente SFTP_CONFIG_FILE
     * 3. Propriedade do sistema sftp.config.file
     * 4. Arquivo padrão application.properties no classpath
     * @param args Argumentos da linha de comando.
     * @return O caminho do arquivo de configuração.
     * 
     * @author Anderson Silva
     * 
     */
    private static String getConfigFilePath(String[] args) {
	        // 1. Verificar argumento da linha de comando
	        if (args.length > 0 && !args[0].startsWith("-")) {
	            return args[0];
	        }
	        
	        // 2. Verificar variável de ambiente
	        String envConfig = System.getenv("SFTP_CONFIG_FILE");
	        if (envConfig != null && !envConfig.trim().isEmpty()) {
	            return envConfig;
	        }
	        
	        // 3. Verificar propriedade do sistema
	        String systemConfig = System.getProperty("sftp.config.file");
	        if (systemConfig != null && !systemConfig.trim().isEmpty()) {
	            return systemConfig;
	        }
	        
	        // 4. Usar valor padrão
	        return "application.properties";
	    }
	    
/**
     * Verifica se o arquivo de configuração existe no sistema de arquivos ou no classpath.
     * @param configFilePath O caminho do arquivo de configuração.
     * @return true se o arquivo existir, false caso contrário.
     */
    private static boolean configFileExists(String configFilePath) {
	        if (configFilePath == null || configFilePath.trim().isEmpty()) {
	            return false;
	        }
	        
	        // Verificar se é um arquivo no sistema de arquivos
	        File file = new File(configFilePath);
	        if (file.exists() && file.isFile()) {
	            return true;
	        }
	        
	        // Verificar se existe no classpath (quando não é caminho absoluto)
	        try {
	            ClassLoader classLoader = Application.class.getClassLoader();
	            return classLoader.getResource(configFilePath) != null;
	        } catch (Exception e) {
	            return false;
	        }
	    }
	    
    /**
     * Exibe a ajuda de uso da aplicação no console.
     * 
     * @author Anderson Silva
     * 
     */
    private static void showHelp() {
	        System.out.println();
	        System.out.println("SFTP Downloader/Uploader - Aplicação para transferência de arquivos via SFTP");
	        System.out.println();
	        System.out.println("USO:");
	        System.out.println("  java -jar sftp-downloader-1.0.0.jar [ARQUIVO_DE_CONFIGURACAO]");
	        System.out.println("  java -jar sftp-downloader-1.0.0.jar --help");
	        System.out.println();
	        System.out.println("OPÇÕES:");
	        System.out.println("  ARQUIVO_DE_CONFIGURACAO  Caminho para o arquivo de propriedades");
	        System.out.println("  --help, -h               Mostra esta mensagem de ajuda");
	        System.out.println();
	        System.out.println("MÉTODOS PARA ESPECIFICAR O ARQUIVO DE CONFIGURAÇÃO:");
	        System.out.println();
	        System.out.println("  1. Argumento na linha de comando:");
	        System.out.println("     java -jar sftp-downloader-1.0.0.jar /caminho/application.properties");
	        System.out.println();
	        System.out.println("  2. Variável de ambiente SFTP_CONFIG_FILE:");
	        System.out.println("     export SFTP_CONFIG_FILE=/caminho/application.properties");
	        System.out.println("     java -jar sftp-downloader-1.0.0.jar");
	        System.out.println();
	        System.out.println("  3. Propriedade do sistema:");
	        System.out.println("     java -Dsftp.config.file=/caminho/application.properties -jar sftp-downloader-1.0.0.jar");
	        System.out.println();
	        System.out.println("  4. Padrão (se nenhum for especificado):");
	        System.out.println("     java -jar sftp-downloader-1.0.0.jar");
	        System.out.println("     -> Busca por 'application.properties' no classpath");
	        System.out.println();
	        System.out.println("EXEMPLOS PRÁTICOS:");
	        System.out.println();
	        System.out.println("  # Usando arquivo específico:");
	        System.out.println("  java -jar sftp-downloader-1.0.0.jar /home/usuario/config/sftp.properties");
	        System.out.println();
	        System.out.println("  # No Windows:");
	        System.out.println("  java -jar sftp-downloader-1.0.0.jar C:\\app\\config.properties");
	        System.out.println();
	        System.out.println("  # Usando propriedade do sistema:");
	        System.out.println("  java -Dsftp.config.file=config/producao.properties -jar sftp-downloader-1.0.0.jar");
	        System.out.println();
	        System.out.println("  # No agendamento (cron):");
	        System.out.println("  0 6 * * * java -jar /app/sftp-downloader-1.0.0.jar /app/config/application.properties");
	        System.out.println();
	        System.out.println("ARQUIVO DE CONFIGURAÇÃO:");
	        System.out.println("  O arquivo deve conter propriedades como:");
	        System.out.println("  sftp.host=ftp.servidor.com");
	        System.out.println("  sftp.username=usuario");
	        System.out.println("  sftp.password=senha");
	        System.out.println("  app.mode=DOWNLOAD|UPLOAD|BOTH");
	        System.out.println();
	    }
}
	