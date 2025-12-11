package DatoferumCli.model;

/**
 * Classe de modelo para armazenar todas as configurações de conexão e operação SFTP.
 * As propriedades são carregadas a partir do arquivo application.properties.
 * 
 * @author Anderson Silva
 * 
 */
public class SftpConfig {
    private String host;
    private int port;
    private String username;
    private String password;
    private String remoteDirectory;
    private int sessionTimeout;
    private int channelTimeout;
    private String uploadRemoteDirectory;
    private String uploadFilePattern;
    private boolean deleteAfterUpload;
    private boolean backupBeforeUpload;
    private String backupDirectory;
    
    // Construtores
    /**
     * Construtor padrão.
     */
    public SftpConfig() {}
    
    // Getters e Setters
    /**
     * Retorna o host do servidor SFTP.
     * @return O host.
     */
    public String getHost() { return host; }
    /**
     * Define o host do servidor SFTP.
     * @param host O host a ser definido.
     */
    public void setHost(String host) { this.host = host; }
    
    /**
     * Retorna a porta do servidor SFTP.
     * @return A porta.
     */
    public int getPort() { return port; }
    /**
     * Define a porta do servidor SFTP.
     * @param port A porta a ser definida.
     */
    public void setPort(int port) { this.port = port; }
    
    /**
     * Retorna o nome de usuário para autenticação.
     * @return O nome de usuário.
     */
    public String getUsername() { return username; }
    /**
     * Define o nome de usuário para autenticação.
     * @param username O nome de usuário a ser definido.
     */
    public void setUsername(String username) { this.username = username; }
    
    /**
     * Retorna a senha para autenticação.
     * @return A senha.
     */
    public String getPassword() { return password; }
    /**
     * Define a senha para autenticação.
     * @param password A senha a ser definida.
     */
    public void setPassword(String password) { this.password = password; }
    
    /**
     * Retorna o diretório remoto padrão para download.
     * @return O diretório remoto.
     */
    public String getRemoteDirectory() { return remoteDirectory; }
    /**
     * Define o diretório remoto padrão para download.
     * @param remoteDirectory O diretório remoto a ser definido.
     */
    public void setRemoteDirectory(String remoteDirectory) { this.remoteDirectory = remoteDirectory; }
    
    /**
     * Retorna o tempo limite da sessão SFTP.
     * @return O tempo limite em milissegundos.
     */
    public int getSessionTimeout() { return sessionTimeout; }
    /**
     * Define o tempo limite da sessão SFTP.
     * @param sessionTimeout O tempo limite em milissegundos.
     */
    public void setSessionTimeout(int sessionTimeout) { this.sessionTimeout = sessionTimeout; }
    
    /**
     * Retorna o tempo limite do canal SFTP.
     * @return O tempo limite em milissegundos.
     */
    public int getChannelTimeout() { return channelTimeout; }
    /**
     * Define o tempo limite do canal SFTP.
     * @param channelTimeout O tempo limite em milissegundos.
     */
    public void setChannelTimeout(int channelTimeout) { this.channelTimeout = channelTimeout; }
    
    /**
     * Retorna o diretório remoto para upload.
     * @return O diretório remoto de upload.
     */
    public String getUploadRemoteDirectory() { return uploadRemoteDirectory; }
    /**
     * Define o diretório remoto para upload.
     * @param uploadRemoteDirectory O diretório remoto de upload a ser definido.
     */
    public void setUploadRemoteDirectory(String uploadRemoteDirectory) { this.uploadRemoteDirectory = uploadRemoteDirectory; }
    
    /**
     * Retorna o padrão de arquivo para upload.
     * @return O padrão de arquivo (glob).
     */
    public String getUploadFilePattern() { return uploadFilePattern; }
    /**
     * Define o padrão de arquivo para upload.
     * @param uploadFilePattern O padrão de arquivo (glob) a ser definido.
     */
    public void setUploadFilePattern(String uploadFilePattern) { this.uploadFilePattern = uploadFilePattern; }
    
    /**
     * Verifica se os arquivos locais devem ser deletados após o upload.
     * @return true se devem ser deletados, false caso contrário.
     */
    public boolean isDeleteAfterUpload() { return deleteAfterUpload; }
    /**
     * Define se os arquivos locais devem ser deletados após o upload.
     * @param deleteAfterUpload true para deletar, false para manter.
     */
    public void setDeleteAfterUpload(boolean deleteAfterUpload) { this.deleteAfterUpload = deleteAfterUpload; }
    
    /**
     * Verifica se um backup deve ser feito antes do upload.
     * @return true se um backup deve ser feito, false caso contrário.
     */
    public boolean isBackupBeforeUpload() { return backupBeforeUpload; }
    /**
     * Define se um backup deve ser feito antes do upload.
     * @param backupBeforeUpload true para fazer backup, false caso contrário.
     */
    public void setBackupBeforeUpload(boolean backupBeforeUpload) { this.backupBeforeUpload = backupBeforeUpload; }
    
    /**
     * Retorna o diretório local de backup.
     * @return O caminho do diretório de backup.
     */
    public String getBackupDirectory() { return backupDirectory; }
    /**
     * Define o diretório local de backup.
     * @param backupDirectory O caminho do diretório de backup a ser definido.
     */
    public void setBackupDirectory(String backupDirectory) { this.backupDirectory = backupDirectory; }
}