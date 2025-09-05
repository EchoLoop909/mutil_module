package bkav.com.springboot.ResHelper;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TrinoStats {
    private String state;
    private boolean queued;
    private boolean scheduled;
    private int nodes;
    private int totalSplits;
    private int queuedSplits;
    private int runningSplits;
    private int completedSplits;
    private long planningTimeMillis;
    private long analysisTimeMillis;
    private long cpuTimeMillis;
    private long wallTimeMillis;
    private long queuedTimeMillis;
    private long elapsedTimeMillis;
    private long finishingTimeMillis;
    private long physicalInputTimeMillis;
    private long processedRows;
    private long processedBytes;
    private long physicalInputBytes;
    private long physicalWrittenBytes;
    private long internalNetworkInputBytes;
    private long peakMemoryBytes;
    private long spilledBytes;
}