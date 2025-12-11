package DatoferumCli.model;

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
    public SftpConfig() {}
    
    // Getters e Setters
    public String getHost() { return host; }
    public void setHost(String host) { this.host = host; }
    
    public int getPort() { return port; }
    public void setPort(int port) { this.port = port; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getRemoteDirectory() { return remoteDirectory; }
    public void setRemoteDirectory(String remoteDirectory) { this.remoteDirectory = remoteDirectory; }
    
    public int getSessionTimeout() { return sessionTimeout; }
    public void setSessionTimeout(int sessionTimeout) { this.sessionTimeout = sessionTimeout; }
    
    public int getChannelTimeout() { return channelTimeout; }
    public void setChannelTimeout(int channelTimeout) { this.channelTimeout = channelTimeout; }
    
    public String getUploadRemoteDirectory() { return uploadRemoteDirectory; }
    public void setUploadRemoteDirectory(String uploadRemoteDirectory) { this.uploadRemoteDirectory = uploadRemoteDirectory; }
    
    public String getUploadFilePattern() { return uploadFilePattern; }
    public void setUploadFilePattern(String uploadFilePattern) { this.uploadFilePattern = uploadFilePattern; }
    
    public boolean isDeleteAfterUpload() { return deleteAfterUpload; }
    public void setDeleteAfterUpload(boolean deleteAfterUpload) { this.deleteAfterUpload = deleteAfterUpload; }
    
    public boolean isBackupBeforeUpload() { return backupBeforeUpload; }
    public void setBackupBeforeUpload(boolean backupBeforeUpload) { this.backupBeforeUpload = backupBeforeUpload; }
    
    public String getBackupDirectory() { return backupDirectory; }
    public void setBackupDirectory(String backupDirectory) { this.backupDirectory = backupDirectory; }
}