package com.EstoqueFacil.EstoqueFacil.cluster;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Agenda ciclos periódicos de sincronização quando o cluster Multi-Master está habilitado.
 */
@Component
public class ClusterSyncScheduler {

    private final ClusterProperties properties;
    private final ClusterSyncService syncService;

    public ClusterSyncScheduler(ClusterProperties properties, ClusterSyncService syncService) {
        this.properties = properties;
        this.syncService = syncService;
    }

    @Scheduled(
            fixedDelayString = "${cluster.sync-interval-ms:3000}",
            initialDelayString = "${cluster.sync-interval-ms:3000}"
    )
    public void runSyncCycle() {
        if (!properties.isEnabled()) {
            return;
        }
        syncService.syncWithAllPeers();
    }
}
