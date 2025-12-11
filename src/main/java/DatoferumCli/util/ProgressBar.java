package DatoferumCli.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Classe utilitária para exibir uma barra de progresso no console durante
 * operações de transferência de arquivos.
 * 
 * @author Anderson Silva
 * 
 */
public class ProgressBar {
    private static final Logger logger = LoggerFactory.getLogger(ProgressBar.class);
    
    private final String taskName;
    private final long totalSize;
    private long currentSize;
    private final int barWidth;
    private long startTime;
    
    /**
     * Construtor com largura de barra padrão (50).
     * @param taskName Nome da tarefa (ex: "Download do Arquivo X").
     * @param totalSize Tamanho total da transferência em bytes.
     * 
     * @author Anderson Silva
     * 
     */
    public ProgressBar(String taskName, long totalSize) {
        this(taskName, totalSize, 50);
    }
    
    /**
     * Construtor completo.
     * @param taskName Nome da tarefa.
     * @param totalSize Tamanho total da transferência em bytes.
     * @param barWidth Largura da barra de progresso em caracteres.
     * 
     * @author Anderson Silva
     * 
     */
    public ProgressBar(String taskName, long totalSize, int barWidth) {
        this.taskName = taskName;
        this.totalSize = totalSize;
        this.barWidth = barWidth;
        this.currentSize = 0;
        this.startTime = System.currentTimeMillis();
    }
    
    /**
     * Atualiza o progresso da transferência com a quantidade de bytes transferidos
     * desde a última atualização.
     * @param bytesTransferred O número de bytes transferidos.
     * 
     * @author Anderson Silva
     * 
     */
    public void update(long bytesTransferred) {
        this.currentSize += bytesTransferred;
        printProgress();
    }
    
    /**
     * Define o tamanho atual da transferência.
     * @param currentSize O total de bytes transferidos até o momento.
     * 
     * @author Anderson Silva
     * 
     */
    public void setCurrentSize(long currentSize) {
        this.currentSize = currentSize;
        printProgress();
    }
    
    private void printProgress() {
        if (totalSize <= 0) return;
        
        double percentage = (double) currentSize / totalSize * 100;
        int progress = (int) (percentage * barWidth / 100);
        
        StringBuilder bar = new StringBuilder("[");
        for (int i = 0; i < barWidth; i++) {
            if (i < progress) {
                bar.append("=");
            } else if (i == progress) {
                bar.append(">");
            } else {
                bar.append(" ");
            }
        }
        bar.append("]");
        
        // Calcular velocidade e tempo restante
        long elapsedTime = System.currentTimeMillis() - startTime;
        double speed = (elapsedTime > 0) ? (currentSize / 1024.0 / 1024.0) / (elapsedTime / 1000.0) : 0;
        long remainingTime = (speed > 0) ? (long) ((totalSize - currentSize) / 1024.0 / 1024.0 / speed) : 0;
        
        String progressText = String.format("%s %s %.1f%% (%s/%s) %.1f MB/s ETA: %ds",
                taskName,
                bar.toString(),
                percentage,
                formatSize(currentSize),
                formatSize(totalSize),
                speed,
                remainingTime);
        
        // Usar logger se for 100%, senão print no console para atualização em linha
        if (percentage >= 100) {
            logger.info(progressText);
        } else {
            System.out.print("\r" + progressText);
        }
    }
    
    /**
     * Finaliza a barra de progresso, garantindo que ela exiba 100% e adicionando uma nova linha.
     * 
     * @author Anderson Silva
     * 
     */
    public void complete() {
        this.currentSize = this.totalSize;
        printProgress();
        System.out.println(); // Nova linha ao finalizar
    }
    
    private String formatSize(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        } else if (bytes < 1024 * 1024) {
            return String.format("%.1f KB", bytes / 1024.0);
        } else if (bytes < 1024 * 1024 * 1024) {
            return String.format("%.1f MB", bytes / (1024.0 * 1024.0));
        } else {
            return String.format("%.1f GB", bytes / (1024.0 * 1024.0 * 1024.0));
        }
    }
}
