package DatoferumCli.util;

import com.jcraft.jsch.SftpProgressMonitor;

public class myProgressMonitor implements SftpProgressMonitor {
    private final ProgressBar progressBar;
    private final String filename;
    private long totalSize;
    
    public myProgressMonitor(String filename, long totalSize) {
        this.filename = filename;
        this.totalSize = totalSize;
        this.progressBar = new ProgressBar(filename, totalSize);
    }
    
    @Override
    public void init(int op, String src, String dest, long max) {
        this.totalSize = max;
        progressBar.update(0);
    }
    
    @Override
    public boolean count(long count) {
        progressBar.update(count);
        return true;
    }
    
    @Override
    public void end() {
        progressBar.complete();
    }
    
    public void setTotalSize(long totalSize) {
        this.totalSize = totalSize;
    }
}