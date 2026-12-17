/**
 * connectionRules — Realistic HLD topology connection validation.
 *
 * Prevents architecturally invalid connections (e.g. Users → Database directly)
 * and returns a clear, educational explanation for the toast notification.
 */

import type { ComponentKind, TopologyEdge, TopologyNode } from './types';

export interface ConnectionValidation {
  allowed: boolean;
  reason?: string;
}

const CLIENT_ALLOWED_TARGETS = new Set<ComponentKind>([
  'dns',
  'cdn',
  'load_balancer',
  'api_gateway',
  'rate_limiter',
  'service',
  'monitoring',
]);

const DATABASE_ALLOWED_TARGETS = new Set<ComponentKind>([
  'read_replica',
  'queue',
  'event_stream',
  'monitoring',
]);

const CACHE_ALLOWED_TARGETS = new Set<ComponentKind>([
  'database',
  'read_replica',
  'object_storage',
  'monitoring',
]);

export function validateConnection(
  from: TopologyNode,
  to: TopologyNode,
  existingEdges: TopologyEdge[] = [],
): ConnectionValidation {
  if (from.id === to.id) {
    return { allowed: false, reason: 'Cannot connect a component to itself.' };
  }

  if (existingEdges.some(e => e.fromId === from.id && e.toId === to.id)) {
    return { allowed: false, reason: `${from.label} is already connected to ${to.label}.` };
  }

  // Nothing routes traffic into a client traffic generator
  if (to.kind === 'client') {
    return {
      allowed: false,
      reason: `Cannot connect ${from.label} into ${to.label} — Users/Load only generates outgoing traffic.`,
    };
  }

  // Clients cannot bypass compute/edge to talk directly to DB, Redis, Queues, Workers, Storage
  if (from.kind === 'client' && !CLIENT_ALLOWED_TARGETS.has(to.kind)) {
    const targetName =
      to.kind === 'database' ? 'a Database' :
      to.kind === 'read_replica' ? 'a Read Replica' :
      to.kind === 'cache' ? 'Redis Cache' :
      to.kind === 'queue' || to.kind === 'event_stream' ? 'a Queue / Stream' :
      to.kind === 'worker' ? 'a Background Worker' :
      to.kind === 'object_storage' ? 'Object Storage' :
      to.label;
    return {
      allowed: false,
      reason: `Users cannot connect directly to ${targetName} — route through an App Server, API Gateway, or Load Balancer first.`,
    };
  }

  // Databases only replicate to read replicas or emit CDC events
  if (from.kind === 'database' && !DATABASE_ALLOWED_TARGETS.has(to.kind)) {
    return {
      allowed: false,
      reason: `Database cannot initiate requests to ${to.label} — connect a Read Replica or Queue/Stream instead.`,
    };
  }

  // Read replicas and Object Storage are terminal data stores
  if ((from.kind === 'read_replica' || from.kind === 'object_storage') && to.kind !== 'monitoring') {
    return {
      allowed: false,
      reason: `${from.label} is a terminal data store and cannot forward traffic to ${to.label}.`,
    };
  }

  // Cache (read-through / write-through) only forwards misses to origin data stores
  if (from.kind === 'cache' && !CACHE_ALLOWED_TARGETS.has(to.kind)) {
    return {
      allowed: false,
      reason: `Redis Cache can only forward misses to a Database, Read Replica, or Object Storage.`,
    };
  }

  return { allowed: true };
}
