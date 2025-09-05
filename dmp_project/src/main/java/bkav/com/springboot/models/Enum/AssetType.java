package bkav.com.springboot.models.Enum;

import java.util.Locale;

public enum AssetType {
    APP("App"),
    DASHBROARDS("Dashboard"),
    DATAFLOWS("DataFlow"),
    DATAPIPELINES("Pipeline"),
    DATAWAREHOUSE("Warehouse"),
    DATASOURCE("Datasource");

    private final String label;

    AssetType(String label) { this.label = label; }

    public String getLabel() { return label; }

    public static AssetType fromString(String raw) {
        if (raw == null) return null;
        String n = raw.trim().toLowerCase(Locale.ROOT);
        switch (n) {
            case "app": return APP;
            case "dashboard": return DASHBROARDS; // giữ đúng chính tả entity của bạn
            case "dataflow": return DATAFLOWS;
            case "pipeline": return DATAPIPELINES;
            case "warehouse": return DATAWAREHOUSE;
            case "datasource": return DATASOURCE;
            default: return null;
        }
    }
}