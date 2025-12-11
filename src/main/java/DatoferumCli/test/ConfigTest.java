package DatoferumCli.test;

import DatoferumCli.config.AppConfig;
import DatoferumCli.model.SftpConfig;

/**
 * Classe para teste e verificação de carga dos parametros de configuração!
 * 
 * 
 * @author Anderson Silva
 * 
 */
public class ConfigTest {
    public static void main(String[] args) {
        System.out.println("=== TESTANDO CONFIGURAÇÕES ===");
        
        // Testar com arquivo padrão
        AppConfig appConfig = new AppConfig();
        
        System.out.println("Modo da App: " + appConfig.getAppMode());
        System.out.println("Diretório Base: " + appConfig.getLocalBaseDirectory());
        System.out.println("Diretório Upload: " + appConfig.getUploadSourceDirectory());
        System.out.println("Máximo de Tentativas: " + appConfig.getMaxRetries());
        
        SftpConfig sftpConfig = appConfig.getSftpConfig();
        System.out.println("Host SFTP: " + sftpConfig.getHost());
        System.out.println("Usuário: " + sftpConfig.getUsername());
        System.out.println("Diretório Remoto: " + sftpConfig.getRemoteDirectory());
        System.out.println("Diretório Upload Remoto: " + sftpConfig.getUploadRemoteDirectory());
        
        System.out.println("=== TESTE CONCLUÍDO ===");
    }
}