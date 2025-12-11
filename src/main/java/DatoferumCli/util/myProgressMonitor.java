package DatoferumCli.util;

import com.jcraft.jsch.SftpProgressMonitor;

/**
 * Implementação da interface {@link SftpProgressMonitor} da JSch para
 * monitorar o progresso de transferências SFTP e atualizar uma {@link ProgressBar}.
 * 
 * @author Anderson Silva
 * 
 */
public class myProgressMonitor implements SftpProgressMonitor {
    private final ProgressBar progressBar;
    private final String filename;
    private long totalSize;
    
    /**
     * Construtor.
     * @param filename O nome do arquivo sendo transferido.
     * @param totalSize O tamanho total do arquivo em bytes.
     * 
     * @author Anderson Silva
     * 
     */
    public myProgressMonitor(String filename, long totalSize) {
        this.filename = filename;
        this.totalSize = totalSize;
        this.progressBar = new ProgressBar(filename, totalSize);
    }
    
    /**
     * Chamado no início da transferência.
     * @param op A operação (GET ou PUT).
     * @param src O caminho de origem.
     * @param dest O caminho de destino.
     * @param max O tamanho total do arquivo.
     * 
     * @author Anderson Silva
     * 
     */
    @Override
    public void init(int op, String src, String dest, long max) {
        this.totalSize = max;
        progressBar.update(0);
    }
    
    /**
     * Chamado periodicamente para atualizar o progresso.
     * @param count O número de bytes transferidos desde a última chamada.
     * @return true para continuar a transferência, false para abortar.
     * 
     * @author Anderson Silva
     * 
     */
    @Override
    public boolean count(long count) {
        progressBar.update(count);
        return true;
    }
    
    /**
     * Chamado ao final da transferência.
     * 
     * @author Anderson Silva
     * 
     */
    @Override
    public void end() {
        progressBar.complete();
    }
    
    /**
     * Define o tamanho total do arquivo.
     * @param totalSize O novo tamanho total.
     * 
     * @author Anderson Silva
     * 
     */
    public void setTotalSize(long totalSize) {
        this.totalSize = totalSize;
    }
}