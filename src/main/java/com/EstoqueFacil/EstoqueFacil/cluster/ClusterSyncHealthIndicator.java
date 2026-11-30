package com.EstoqueFacil.EstoqueFacil.cluster;

import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

/**
 * Indicador de saúde do nó no cluster Multi-Master.
 * Mantém status UP mesmo quando os outros nós estiverem desligados, pois o nó local continua gravando.
 */
@Component("clusterSync")
public class ClusterSyncHealthIndicator implements HealthIndicator {

    private final ClusterSyncService syncService;

    public ClusterSyncHealthIndicator(ClusterSyncService syncService) {
        this.syncService = syncService;
    }

    @Override
    public Health health() {
        ClusterStatusDto status = syncService.getClusterStatus();
        if (!status.enabled()) {
            return Health.up()
                    .withDetail("mode", "SINGLE_NODE")
                    .build();
        }

        long onlinePeers = status.peers().stream().filter(PeerStatusDto::online).count();
        int totalPeers = status.peers().size();
        String mode = (totalPeers == 0 || onlinePeers == totalPeers) ? "MESH_HEALTHY" : "DEGRADED_STANDALONE";

        return Health.up()
                .withDetail("mode", mode)
                .withDetail("nodeId", status.nodeId())
                .withDetail("totalNodes", status.totalNodes())
                .withDetail("onlinePeers", onlinePeers)
                .withDetail("totalPeers", totalPeers)
                .withDetail("conflicts", status.totalConflicts())
                .build();
    }
}
