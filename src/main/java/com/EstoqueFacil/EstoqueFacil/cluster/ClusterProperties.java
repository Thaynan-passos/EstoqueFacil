package com.EstoqueFacil.EstoqueFacil.cluster;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * Propriedades de configuração do nó no cluster Multi-Master.
 */
@ConfigurationProperties(prefix = "cluster")
public class ClusterProperties {

    private boolean enabled = false;
    private int nodeId = 1;
    private int totalNodes = ClusterConstants.DEFAULT_TOTAL_NODES;
    private List<String> peers = new ArrayList<>();
    private String syncSecret = "";
    private long syncIntervalMs = ClusterConstants.DEFAULT_SYNC_INTERVAL_MS;
    private int httpTimeoutMs = ClusterConstants.DEFAULT_HTTP_TIMEOUT_MS;
    private int batchSize = ClusterConstants.DEFAULT_BATCH_SIZE;
    private boolean seedEnabled = true;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public int getNodeId() {
        return nodeId;
    }

    public void setNodeId(int nodeId) {
        this.nodeId = nodeId;
    }

    public int getTotalNodes() {
        return totalNodes;
    }

    public void setTotalNodes(int totalNodes) {
        this.totalNodes = totalNodes;
    }

    public List<String> getPeers() {
        return peers;
    }

    public void setPeers(List<String> peers) {
        if (peers == null) {
            this.peers = new ArrayList<>();
            return;
        }
        List<String> normalized = new ArrayList<>();
        for (String peer : peers) {
            if (peer == null) {
                continue;
            }
            String trimmed = peer.trim();
            while (trimmed.endsWith("/")) {
                trimmed = trimmed.substring(0, trimmed.length() - 1);
            }
            if (!trimmed.isEmpty()) {
                normalized.add(trimmed);
            }
        }
        this.peers = normalized;
    }

    public String getSyncSecret() {
        return syncSecret;
    }

    public void setSyncSecret(String syncSecret) {
        this.syncSecret = syncSecret == null ? "" : syncSecret.trim();
    }

    public long getSyncIntervalMs() {
        return syncIntervalMs;
    }

    public void setSyncIntervalMs(long syncIntervalMs) {
        this.syncIntervalMs = syncIntervalMs;
    }

    public int getHttpTimeoutMs() {
        return httpTimeoutMs;
    }

    public void setHttpTimeoutMs(int httpTimeoutMs) {
        this.httpTimeoutMs = httpTimeoutMs;
    }

    public int getBatchSize() {
        return batchSize;
    }

    public void setBatchSize(int batchSize) {
        this.batchSize = batchSize;
    }

    public boolean isSeedEnabled() {
        return seedEnabled;
    }

    public void setSeedEnabled(boolean seedEnabled) {
        this.seedEnabled = seedEnabled;
    }

    /**
     * Valida os parâmetros obrigatórios quando o modo cluster está ativo.
     */
    public void validate() {
        if (!enabled) {
            return;
        }
        if (totalNodes < 1) {
            throw new IllegalStateException("Configuração inválida do cluster: totalNodes deve ser maior ou igual a 1.");
        }
        if (nodeId < 1 || nodeId > totalNodes) {
            throw new IllegalStateException(
                    "Configuração inválida do cluster: nodeId (" + nodeId + ") deve estar entre 1 e " + totalNodes + "."
            );
        }
        if (syncSecret == null || syncSecret.isBlank()) {
            throw new IllegalStateException(
                    "Configuração inválida do cluster: CLUSTER_SYNC_SECRET deve ser definido quando CLUSTER_ENABLED=true."
            );
        }
        if (batchSize < 1 || batchSize > ClusterConstants.MAX_BATCH_SIZE) {
            throw new IllegalStateException(
                    "Configuração inválida do cluster: batchSize deve estar entre 1 e " + ClusterConstants.MAX_BATCH_SIZE + "."
            );
        }
        if (httpTimeoutMs < 100) {
            throw new IllegalStateException("Configuração inválida do cluster: httpTimeoutMs deve ser maior ou igual a 100 ms.");
        }
        if (syncIntervalMs < 200) {
            throw new IllegalStateException("Configuração inválida do cluster: syncIntervalMs deve ser maior ou igual a 200 ms.");
        }
    }
}
