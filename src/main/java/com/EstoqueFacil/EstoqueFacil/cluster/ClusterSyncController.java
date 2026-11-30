package com.EstoqueFacil.EstoqueFacil.cluster;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Endpoints HTTP de sincronização interna entre pares e consulta de status do cluster.
 */
@RestController
public class ClusterSyncController {

    private final ClusterProperties properties;
    private final ClusterSyncService syncService;

    public ClusterSyncController(ClusterProperties properties, ClusterSyncService syncService) {
        this.properties = properties;
        this.syncService = syncService;
    }

    @GetMapping("/internal/sync/ping")
    public ResponseEntity<Map<String, Object>> ping() {
        return ResponseEntity.ok(Map.of(
                "status", "OK",
                "nodeId", properties.getNodeId(),
                "totalNodes", properties.getTotalNodes()
        ));
    }

    @GetMapping("/internal/sync/events")
    public ResponseEntity<SyncPullResponse> pullEvents(
            @RequestParam(name = "cursors", required = false) String rawCursors,
            @RequestParam(name = "limit", defaultValue = "200") int limit
    ) {
        Map<Integer, Long> parsedCursors = ClusterSyncService.parseCursors(rawCursors);
        SyncPullResponse response = syncService.pullEventsForPeer(parsedCursors, limit);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/cluster/status")
    public ResponseEntity<ClusterStatusDto> status() {
        return ResponseEntity.ok(syncService.getClusterStatus());
    }
}
