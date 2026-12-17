/**
 * Lab Scenario: "HLD Blank Studio" — Open-Ended System Design Sandbox
 *
 * Starts with a completely blank canvas (0 nodes, 0 edges).
 * Users drag/drop components (Users/Load, App Server, Database, Redis, Load Balancer, etc.),
 * configure realistic hardware & network specs (vCPU, RAM, Storage, IOPS, Internet/NIC speed,
 * RPS, payload size), connect them, and run load tests to see what breaks first.
 */

import type { LabScenario, Topology } from '../engine/types';

export const blankSandboxScenario: LabScenario = {
  engineVersion: '1.0.0',
  schemaVersion: 1,

  id:      'hld-blank-studio-v1',
  slug:    'hld-blank-studio',
  version: 1,
  domain:  'system_design',

  title:       'HLD Blank Studio',
  description: 'Start with a blank canvas. Place App Servers, Databases, Redis, and Load Balancers, configure RAM, Storage, CPU, and Network Speed, then run load tests to break and improve your architecture.',

  objectives: [],

  seed: 42,

  initialTopology: {
    schemaVersion: 2,
    nodes: [],
    edges: [],
  },

  workload: {
    baseRequestsPerSecond: 500,
    burstMultiplier:       1,
    burstAtMs:             9_999_999,
    burstDurationMs:       0,
    readRatio:             0.8,
    totalDurationMs:       Number.MAX_SAFE_INTEGER,
  },

  scheduledEvents: [],

  availableActions: [
    'add_node',
    'remove_node',
    'add_edge',
    'remove_edge',
    'configure_node',
    'scale_replicas',
    'trigger_failure',
    'trigger_recovery',
  ],

  constraints: {
    maxNodes: 16,
    maxEdges: 30,
    allowedKinds: [
      'client',
      'service',
      'database',
      'cache',
      'load_balancer',
      'read_replica',
      'api_gateway',
      'cdn',
      'dns',
      'rate_limiter',
      'circuit_breaker',
      'queue',
      'event_stream',
      'worker',
      'object_storage',
      'monitoring',
    ],
    lockedNodeIds: [],
  },

  evaluationRules: [],

  debrief: {
    title: 'HLD Blank Studio',
    markdown: 'Experiment freely: test capacity limits, observe which resource saturates first (CPU, RAM, Network, Storage, or DB Connections), and iterate on your design.',
  },
};

export interface SandboxPreset {
  id: string;
  name: string;
  description: string;
  topology: Topology;
}

export const SANDBOX_PRESETS: SandboxPreset[] = [
  {
    id: 'blank',
    name: 'Blank Canvas',
    description: 'Empty workspace — build from scratch',
    topology: { schemaVersion: 2, nodes: [], edges: [] },
  },
  {
    id: 'simple-app-db',
    name: 'Starter: App + DB (10GB RAM / 50GB)',
    description: '1,000 users hitting a single App Server & Database',
    topology: {
      schemaVersion: 2,
      nodes: [
        {
          id: 'client-1',
          kind: 'client',
          label: 'Users (1,000)',
          config: {
            concurrentUsers: 1000,
            requestsPerSecond: 500,
            payloadSizeKb: 32,
            burstFactor: 1,
            readRatio: 0.8,
          },
          position: { x: 60, y: 180 },
        },
        {
          id: 'service-1',
          kind: 'service',
          label: 'App Server',
          config: {
            replicas: 1,
            cpuCores: 4,
            memoryMb: 10240,       // 10 GB RAM
            storageGb: 50,         // 50 GB Storage
            networkBandwidthMbps: 1000,
            maxRequestsPerSecond: 600,
            avgServiceTimeMs: 40,
            maxConcurrentRequests: 300,
          },
          position: { x: 320, y: 180 },
        },
        {
          id: 'db-1',
          kind: 'database',
          label: 'Database',
          config: {
            engine: 'postgres',
            cpuCores: 4,
            memoryMb: 10240,       // 10 GB RAM
            storageGb: 50,         // 50 GB Storage
            diskIops: 3000,
            networkBandwidthMbps: 1000,
            maxConnections: 100,
            avgQueryTimeMs: 20,
            replicationEnabled: false,
            shardingEnabled: false,
            shardCount: 1,
          },
          position: { x: 590, y: 180 },
        },
      ],
      edges: [
        { id: 'e-1', fromId: 'client-1', toId: 'service-1', label: 'HTTPS' },
        { id: 'e-2', fromId: 'service-1', toId: 'db-1', label: 'SQL' },
      ],
    },
  },
  {
    id: 'app-redis-db',
    name: 'Cached: App + Redis + DB',
    description: 'Look-aside Redis cache offloading 85% of DB reads',
    topology: {
      schemaVersion: 2,
      nodes: [
        {
          id: 'client-1',
          kind: 'client',
          label: 'Users (3,000)',
          config: {
            concurrentUsers: 3000,
            requestsPerSecond: 1500,
            payloadSizeKb: 32,
            burstFactor: 1,
            readRatio: 0.85,
          },
          position: { x: 60, y: 180 },
        },
        {
          id: 'service-1',
          kind: 'service',
          label: 'App Server',
          config: {
            replicas: 2,
            cpuCores: 4,
            memoryMb: 10240,
            storageGb: 50,
            networkBandwidthMbps: 1000,
            maxRequestsPerSecond: 1000,
            avgServiceTimeMs: 30,
            maxConcurrentRequests: 500,
          },
          position: { x: 320, y: 180 },
        },
        {
          id: 'cache-1',
          kind: 'cache',
          label: 'Redis Cache',
          config: {
            maxSizeBytes: 4294967296,
            memoryMb: 4096,
            cpuCores: 2,
            networkBandwidthMbps: 2000,
            maxRequestsPerSecond: 50000,
            avgLatencyMs: 0.8,
            ttlSeconds: 300,
            evictionPolicy: 'lru',
            hitRatioTarget: 0.85,
            warmupSeconds: 10,
          },
          position: { x: 590, y: 80 },
        },
        {
          id: 'db-1',
          kind: 'database',
          label: 'Database',
          config: {
            engine: 'postgres',
            cpuCores: 4,
            memoryMb: 16384,
            storageGb: 100,
            diskIops: 4000,
            networkBandwidthMbps: 1000,
            maxConnections: 150,
            avgQueryTimeMs: 15,
            replicationEnabled: false,
            shardingEnabled: false,
            shardCount: 1,
          },
          position: { x: 590, y: 280 },
        },
      ],
      edges: [
        { id: 'e-1', fromId: 'client-1', toId: 'service-1', label: 'HTTPS' },
        { id: 'e-2', fromId: 'service-1', toId: 'cache-1', label: 'GET/SET' },
        { id: 'e-3', fromId: 'service-1', toId: 'db-1', label: 'SQL' },
      ],
    },
  },
];
