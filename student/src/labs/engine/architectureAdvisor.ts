/**
 * architectureAdvisor — Live HLD Architecture Analyzer.
 *
 * Inspects the user's topology graph and live metrics to surface real-time
 * system design feedback (missing Load Balancer, DB SPOF, unconsumed Queue,
 * missing Cache, disconnected nodes, etc.).
 */

import type { ComponentMetrics, Topology } from './types';

export interface AdvisorTip {
  id: string;
  severity: 'warning' | 'info' | 'success';
  title: string;
  description: string;
  nodeIds?: string[];
}

export function analyzeTopology(
  topology: Topology,
  metrics?: Record<string, ComponentMetrics>,
): AdvisorTip[] {
  const { nodes, edges } = topology;
  if (nodes.length === 0) return [];

  const tips: AdvisorTip[] = [];
  const nodeById = new Map(nodes.map(n => [n.id, n]));

  // 1. Multiple App Servers wired directly from Client without a Load Balancer
  const clients = nodes.filter(n => n.kind === 'client');
  for (const c of clients) {
    const directServices = edges
      .filter(e => e.fromId === c.id)
      .map(e => nodeById.get(e.toId))
      .filter((n): n is NonNullable<typeof n> => !!n && n.kind === 'service');
    if (directServices.length >= 2) {
      tips.push({
        id: `no-lb-${c.id}`,
        severity: 'warning',
        title: 'Multiple App Servers without a Load Balancer',
        description: `${c.label} connects directly to ${directServices.length} App Servers. Place a Load Balancer in front for health checks, failover, and even traffic distribution.`,
        nodeIds: directServices.map(s => s.id),
      });
    }
  }

  // 2. Message Queue / Event Stream without a Worker consumer
  const queues = nodes.filter(n => n.kind === 'queue' || n.kind === 'event_stream');
  for (const q of queues) {
    const hasWorker = edges.some(
      e => e.fromId === q.id && nodeById.get(e.toId)?.kind === 'worker',
    );
    if (!hasWorker) {
      tips.push({
        id: `queue-no-worker-${q.id}`,
        severity: 'warning',
        title: `${q.label} has no Worker consumer`,
        description: 'Add a Worker downstream of the queue so background jobs drain at a controlled rate instead of hitting the database directly.',
        nodeIds: [q.id],
      });
    }
  }

  // 3. Single Database SPOF (no Read Replica)
  const dbs = nodes.filter(n => n.kind === 'database');
  const replicas = nodes.filter(n => n.kind === 'read_replica');
  if (dbs.length === 1 && replicas.length === 0 && nodes.length >= 3) {
    tips.push({
      id: 'db-spof',
      severity: 'info',
      title: 'Single Database (SPOF)',
      description: 'All persistence relies on one Database. Wire a Read Replica downstream to offload read queries and improve availability.',
      nodeIds: [dbs[0].id],
    });
  }

  // 4. App Server -> Database with no Redis Cache
  const caches = nodes.filter(n => n.kind === 'cache');
  const services = nodes.filter(n => n.kind === 'service');
  if (services.length > 0 && dbs.length > 0 && caches.length === 0) {
    tips.push({
      id: 'no-cache',
      severity: 'info',
      title: 'No Caching Layer (Redis)',
      description: 'Adding a Redis Cache between your App Server and Database can offload 80%+ of read traffic and slash p50 latency.',
      nodeIds: [services[0].id],
    });
  }

  // 5. Unindexed DB queries enabled
  for (const db of dbs) {
    const cfg = db.config as Record<string, unknown>;
    if (cfg['indexedQueries'] === false) {
      tips.push({
        id: `unindexed-${db.id}`,
        severity: 'warning',
        title: `Full-Table Scans on ${db.label}`,
        description: 'Indexed Queries are disabled (6× slower queries, 4× disk IOPS). Enable B-Tree indexes in the Inspector.',
        nodeIds: [db.id],
      });
    }
  }

  // 6. Disconnected non-client nodes
  if (nodes.length >= 2) {
    const hasIncoming = new Set(edges.map(e => e.toId));
    const disconnected = nodes.filter(n => n.kind !== 'client' && !hasIncoming.has(n.id));
    if (disconnected.length > 0) {
      tips.push({
        id: 'disconnected-nodes',
        severity: 'info',
        title: `${disconnected.length} disconnected component${disconnected.length > 1 ? 's' : ''}`,
        description: `${disconnected.map(d => d.label).join(', ')} will receive 0 RPS until wired into the request flow.`,
        nodeIds: disconnected.map(d => d.id),
      });
    }
  }

  // 7. Active bottleneck alert from live metrics
  if (metrics) {
    for (const n of nodes) {
      const m = metrics[n.id];
      if (m && m.bottleneck && m.bottleneck !== 'healthy') {
        tips.unshift({
          id: `bottleneck-${n.id}`,
          severity: 'warning',
          title: `${n.label} bottleneck: ${m.bottleneck.toUpperCase()} (${Math.round(m.saturation * 100)}%)`,
          description: `Scale ${n.label} resources in the Inspector or offload traffic with caching/replicas.`,
          nodeIds: [n.id],
        });
      }
    }
  }

  // 8. Positive confirmation if no warnings
  if (tips.every(t => t.severity !== 'warning') && nodes.length >= 3) {
    tips.push({
      id: 'healthy-arch',
      severity: 'success',
      title: 'Solid HLD Structure',
      description: 'No major structural anti-patterns detected. Run the Auto-Ramp Break Test to find your exact user capacity limit.',
    });
  }

  return tips;
}
