package DatoferumCli.service;

import com.jcraft.jsch.*;
import DatoferumCli.model.SftpConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Vector;

public class SftpService {
    private static final Logger logger = LoggerFactory.getLogger(SftpService.class);
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");
    
    private final SftpConfig config;
    
    public SftpService(SftpConfig config) {
        this.config = config;
    }
    
    // Métodos de Download (já existentes)
    public List<String> listRemoteFiles() {
        List<String> files = new ArrayList<>();
        ChannelSftp channelSftp = null;
        Session session = null;
        
        try {
            session = createSession();
            channelSftp = openSftpChannel(session);
            
            logger.info("Listando arquivos no diretório remoto: {}", config.getRemoteDirectory());
            channelSftp.cd(config.getRemoteDirectory());
            
            Vector<ChannelSftp.LsEntry> fileList = channelSftp.ls(".*");
            for (ChannelSftp.LsEntry entry : fileList) {
                if (!entry.getAttrs().isDir()) {
                    files.add(entry.getFilename());
                    logger.info("Arquivo encontrado: {} ({} bytes)", 
                               entry.getFilename(), entry.getAttrs().getSize());
                }
            }
            
        } catch (Exception e) {
            logger.error("Erro ao listar arquivos remotos", e);
        } finally {
            closeConnection(channelSftp, session);
        }
        
        return files;
    }
    
    public boolean downloadFiles(String localDirectory, int maxRetries) {
        ChannelSftp channelSftp = null;
        Session session = null;
        int attempt = 0;
        
        while (attempt < maxRetries) {
            try {
                attempt++;
                logger.info("Tentativa {} de {} para download", attempt, maxRetries);
                
                session = createSession();
                channelSftp = openSftpChannel(session);
                
                // Criar diretório local se não existir
                File localDir = new File(localDirectory);
                if (!localDir.exists()) {
                    localDir.mkdirs();
                    logger.info("Diretório local criado: {}", localDirectory);
                }
                
                // Navegar para diretório remoto
                channelSftp.cd(config.getRemoteDirectory());
                
                // Listar e baixar arquivos
                Vector<ChannelSftp.LsEntry> fileList = channelSftp.ls(".*");
                int downloadedFiles = 0;
                
                for (ChannelSftp.LsEntry entry : fileList) {
                    if (!entry.getAttrs().isDir()) {
                        String remoteFile = entry.getFilename();
                        String localFile = localDirectory + File.separator + remoteFile;
                        
                        logger.info("Iniciando download: {} -> {}", remoteFile, localFile);
                        channelSftp.get(remoteFile, localFile);
                        downloadedFiles++;
                        
                        logger.info("Download concluído: {} ({} bytes)", 
                                   remoteFile, new File(localFile).length());
                    }
                }
                
                logger.info("Download finalizado. {} arquivos transferidos.", downloadedFiles);
                return true;
                
            } catch (Exception e) {
                logger.error("Erro na tentativa {} de {}", attempt, maxRetries, e);
                
                if (attempt < maxRetries) {
                    try {
                        Thread.sleep(config.getSessionTimeout());
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                }
            } finally {
                closeConnection(channelSftp, session);
            }
        }
        
        logger.error("Falha após {} tentativas", maxRetries);
        return false;
    }
    
    // NOVOS MÉTODOS DE UPLOAD
    public List<String> listLocalFilesForUpload(String localDirectory, String filePattern) {
        List<String> files = new ArrayList<>();
        try {
            File dir = new File(localDirectory);
            if (!dir.exists() || !dir.isDirectory()) {
                logger.warn("Diretório local não existe: {}", localDirectory);
                return files;
            }
            
            File[] fileList = dir.listFiles((dir1, name) -> 
                name.matches(filePattern.replace("*", ".*").replace("?", "."))
            );
            
            if (fileList != null) {
                for (File file : fileList) {
                    if (file.isFile()) {
                        files.add(file.getName());
                        logger.info("Arquivo local para upload: {} ({} bytes)", 
                                   file.getName(), file.length());
                    }
                }
            }
            
            logger.info("Encontrados {} arquivos para upload", files.size());
            
        } catch (Exception e) {
            logger.error("Erro ao listar arquivos locais", e);
        }
        
        return files;
    }
    
    public boolean uploadFiles(String localDirectory, String filePattern, int maxRetries) {
        ChannelSftp channelSftp = null;
        Session session = null;
        int attempt = 0;
        
        while (attempt < maxRetries) {
            try {
                attempt++;
                logger.info("Tentativa {} de {} para upload", attempt, maxRetries);
                
                session = createSession();
                channelSftp = openSftpChannel(session);
                
                // Verificar se diretório local existe
                File localDir = new File(localDirectory);
                if (!localDir.exists() || !localDir.isDirectory()) {
                    logger.error("Diretório local não existe: {}", localDirectory);
                    return false;
                }
                
                // Criar diretório remoto se necessário
                createRemoteDirectory(channelSftp, config.getUploadRemoteDirectory());
                
                // Navegar para diretório remoto
                channelSftp.cd(config.getUploadRemoteDirectory());
                
                // Listar arquivos locais
                List<String> filesToUpload = listLocalFilesForUpload(localDirectory, filePattern);
                
                if (filesToUpload.isEmpty()) {
                    logger.info("Nenhum arquivo encontrado para upload");
                    return true;
                }
                
                int uploadedFiles = 0;
                
                for (String fileName : filesToUpload) {
                    String localFile = localDirectory + File.separator + fileName;
                    String remoteFile = fileName;
                    
                    // Fazer backup se configurado
                    if (config.isBackupBeforeUpload()) {
                        backupFile(localFile);
                    }
                    
                    logger.info("Iniciando upload: {} -> {}", localFile, remoteFile);
                    
                    try (FileInputStream fileInputStream = new FileInputStream(localFile)) {
                        channelSftp.put(fileInputStream, remoteFile);
                        uploadedFiles++;
                        
                        logger.info("Upload concluído: {} ({} bytes)", 
                                   remoteFile, new File(localFile).length());
                        
                        // Deletar arquivo local se configurado
                        if (config.isDeleteAfterUpload()) {
                            boolean deleted = new File(localFile).delete();
                            if (deleted) {
                                logger.info("Arquivo local deletado: {}", localFile);
                            } else {
                                logger.warn("Não foi possível deletar arquivo local: {}", localFile);
                            }
                        }
                    }
                }
                
                logger.info("Upload finalizado. {} arquivos transferidos.", uploadedFiles);
                return true;
                
            } catch (Exception e) {
                logger.error("Erro na tentativa {} de {}", attempt, maxRetries, e);
                
                if (attempt < maxRetries) {
                    try {
                        Thread.sleep(config.getSessionTimeout());
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                }
            } finally {
                closeConnection(channelSftp, session);
            }
        }
        
        logger.error("Falha no upload após {} tentativas", maxRetries);
        return false;
    }
    
    private void createRemoteDirectory(ChannelSftp channelSftp, String directory) {
        try {
            channelSftp.cd(directory);
            logger.info("Diretório remoto já existe: {}", directory);
        } catch (SftpException e) {
            if (e.id == ChannelSftp.SSH_FX_NO_SUCH_FILE) {
                try {
                    // Criar diretório recursivamente
                    String[] folders = directory.split("/");
                    String path = "";
                    for (String folder : folders) {
                        if (!folder.isEmpty()) {
                            path += "/" + folder;
                            try {
                                channelSftp.mkdir(path);
                                logger.info("Diretório remoto criado: {}", path);
                            } catch (SftpException e2) {
                                // Diretório já existe, continuar
                            }
                        }
                    }
                    channelSftp.cd(directory);
                } catch (SftpException e3) {
                    logger.error("Erro ao criar diretório remoto: {}", directory, e3);
                }
            }
        }
    }
    
    private void backupFile(String filePath) {
        try {
            File sourceFile = new File(filePath);
            if (!sourceFile.exists()) {
                return;
            }
            
            // Criar diretório de backup se não existir
            File backupDir = new File(config.getBackupDirectory());
            if (!backupDir.exists()) {
                backupDir.mkdirs();
            }
            
            // Nome do arquivo de backup com timestamp
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String backupFileName = sourceFile.getName() + "." + timestamp + ".backup";
            Path backupPath = Paths.get(config.getBackupDirectory(), backupFileName);
            
            // Copiar arquivo para backup
            Files.copy(sourceFile.toPath(), backupPath, StandardCopyOption.REPLACE_EXISTING);
            logger.info("Backup criado: {}", backupPath);
            
        } catch (Exception e) {
            logger.error("Erro ao criar backup do arquivo: {}", filePath, e);
        }
    }
    
    // Métodos auxiliares (já existentes)
    private Session createSession() throws JSchException {
        JSch jsch = new JSch();
        Session session = jsch.getSession(config.getUsername(), config.getHost(), config.getPort());
        session.setPassword(config.getPassword());
        
        java.util.Properties sshConfig = new java.util.Properties();
        sshConfig.put("StrictHostKeyChecking", "no");
        session.setConfig(sshConfig);
        
        session.setTimeout(config.getSessionTimeout());
        session.connect();
        
        logger.info("Sessão SFTP conectada: {}@{}:{}", 
                   config.getUsername(), config.getHost(), config.getPort());
        
        return session;
    }
    
    private ChannelSftp openSftpChannel(Session session) throws JSchException {
        Channel channel = session.openChannel("sftp");
        channel.connect(config.getChannelTimeout());
        logger.info("Canal SFTP aberto");
        return (ChannelSftp) channel;
    }
    
    private void closeConnection(ChannelSftp channelSftp, Session session) {
        if (channelSftp != null && channelSftp.isConnected()) {
            channelSftp.disconnect();
            logger.info("Canal SFTP fechado");
        }
        
        if (session != null && session.isConnected()) {
            session.disconnect();
            logger.info("Sessão SFTP fechada");
        }
    }

	public SftpConfig getConfig() {
		// TODO Auto-generated method stub
		return config;
	}
}