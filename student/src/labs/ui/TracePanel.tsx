/**
 * TracePanel — End-to-End Request Trace & Latency Breakdown.
 *
 * Visualizes every request path from Users/Client through the topology as a
 * horizontal latency waterfall, highlighting which hop contributes the most
 * latency or is bottlenecked.
 */

import React from 'react';
import { Activity, AlertTriangle, CheckCircle, ArrowRight } from 'lucide-react';
import type { RequestTrace } from '../engine/types';
import { KIND_META } from './iconMap';

interface TracePanelProps {
  traces: RequestTrace[];
  isRunning: boolean;
  onSelectNode?: (nodeId: string) => void;
}

function hopColor(latencyMs: number, saturation: number): string {
  if (saturation >= 0.9 || latencyMs >= 150) return '#EF4444';
  if (saturation >= 0.7 || latencyMs >= 50) return '#F59E0B';
  return '#10B981';
}

export const TracePanel: React.FC<TracePanelProps> = ({
  traces,
  isRunning,
  onSelectNode,
}) => {
  if (traces.length === 0) {
    return (
      <div style={{
        height: '100%', display: 'flex', flexDirection: 'column',
        alignItems: 'center', justifyContent: 'center', gap: 6,
        color: 'var(--ua-text-muted)', fontSize: 12, textAlign: 'center', padding: 16,
      }}>
        <Activity size={22} opacity={0.5} />
        <p style={{ margin: 0, fontWeight: 600 }}>No request paths to trace yet</p>
        <p style={{ margin: 0, fontSize: 11 }}>
          Connect a <strong>Users / Load</strong> node to downstream components and press <strong>Run</strong> to see end-to-end latency breakdown.
        </p>
      </div>
    );
  }

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 10, paddingBottom: 8 }}>
      {traces.map(trace => {
        const total = Math.max(trace.totalLatencyMs, 0.1);
        const healthy = trace.successRate >= 0.98 && trace.p95LatencyMs < 250;

        return (
          <div
            key={trace.id}
            style={{
              background: 'var(--ua-surface-soft)',
              border: '1px solid var(--ua-border)',
              borderRadius: 10,
              padding: '10px 12px',
            }}
          >
            {/* Path summary header */}
            <div style={{
              display: 'flex', alignItems: 'center', justifyContent: 'space-between',
              gap: 10, flexWrap: 'wrap', marginBottom: 8,
            }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: 6, minWidth: 0 }}>
                {healthy
                  ? <CheckCircle size={13} color="#10B981" />
                  : <AlertTriangle size={13} color="#EF4444" />}
                <span style={{
                  fontSize: 11.5, fontWeight: 700, color: 'var(--ua-text-primary)',
                  overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap',
                }}>
                  {trace.pathLabel}
                </span>
              </div>

              <div style={{ display: 'flex', alignItems: 'center', gap: 8, fontSize: 10.5, fontFamily: 'monospace' }}>
                <span style={{
                  padding: '2px 7px', borderRadius: 6,
                  background: 'var(--ua-surface)', border: '1px solid var(--ua-border)',
                  color: 'var(--ua-text-primary)', fontWeight: 700,
                }}>
                  p50: {trace.totalLatencyMs}ms
                </span>
                <span style={{
                  padding: '2px 7px', borderRadius: 6,
                  background: 'var(--ua-surface)', border: '1px solid var(--ua-border)',
                  color: trace.p95LatencyMs > 250 ? '#EF4444' : 'var(--ua-text-secondary)',
                  fontWeight: 600,
                }}>
                  p95: {trace.p95LatencyMs}ms
                </span>
                <span style={{
                  padding: '2px 7px', borderRadius: 6,
                  background: trace.successRate < 0.95 ? '#FEE2E2' : '#D1FAE5',
                  color: trace.successRate < 0.95 ? '#EF4444' : '#059669',
                  fontWeight: 700,
                }}>
                  {(trace.successRate * 100).toFixed(1)}% ok
                </span>
                {isRunning && (
                  <span style={{ color: 'var(--ua-text-muted)' }}>
                    {trace.throughputRps} req/s
                  </span>
                )}
              </div>
            </div>

            {/* Stacked proportional waterfall bar */}
            <div style={{
              display: 'flex', height: 10, borderRadius: 6, overflow: 'hidden',
              background: 'var(--ua-border)', marginBottom: 8, gap: 1,
            }}>
              {trace.hops.map(hop => {
                const pct = Math.max(4, (hop.latencyMs / total) * 100);
                const color = hopColor(hop.latencyMs, hop.saturation);
                return (
                  <div
                    key={hop.nodeId}
                    title={`${hop.label}: ${hop.latencyMs}ms (${Math.round((hop.latencyMs / total) * 100)}%)`}
                    onClick={() => onSelectNode?.(hop.nodeId)}
                    style={{
                      width: `${pct}%`,
                      background: color,
                      cursor: onSelectNode ? 'pointer' : 'default',
                      transition: 'width 0.25s ease',
                    }}
                  />
                );
              })}
            </div>

            {/* Per-hop breakdown chips */}
            <div style={{ display: 'flex', alignItems: 'center', gap: 6, flexWrap: 'wrap' }}>
              {trace.hops.map((hop, idx) => {
                const meta = KIND_META[hop.kind];
                const color = hopColor(hop.latencyMs, hop.saturation);
                const pct = Math.round((hop.latencyMs / total) * 100);
                return (
                  <React.Fragment key={hop.nodeId}>
                    <button
                      onClick={() => onSelectNode?.(hop.nodeId)}
                      title="Click to inspect & tune this component"
                      style={{
                        display: 'flex', alignItems: 'center', gap: 5,
                        padding: '3px 8px', borderRadius: 7,
                        border: `1px solid ${hop.bottleneck && hop.bottleneck !== 'healthy' ? '#EF4444' : 'var(--ua-border)'}`,
                        background: 'var(--ua-surface)',
                        cursor: onSelectNode ? 'pointer' : 'default',
                        fontSize: 10.5,
                      }}
                    >
                      <span style={{
                        width: 7, height: 7, borderRadius: '50%',
                        background: meta?.color ?? color, flexShrink: 0,
                      }} />
                      <span style={{ fontWeight: 600, color: 'var(--ua-text-primary)' }}>
                        {hop.label}
                      </span>
                      <span style={{ fontFamily: 'monospace', color, fontWeight: 700 }}>
                        {hop.latencyMs}ms
                      </span>
                      <span style={{ fontSize: 9.5, color: 'var(--ua-text-muted)' }}>
                        ({pct}%)
                      </span>
                      {hop.note && (
                        <span style={{
                          fontSize: 9, padding: '1px 4px', borderRadius: 4,
                          background: '#CCFBF1', color: '#0F766E', fontWeight: 700,
                        }}>
                          {hop.note}
                        </span>
                      )}
                      {hop.bottleneck && hop.bottleneck !== 'healthy' && (
                        <span style={{
                          fontSize: 9, padding: '1px 4px', borderRadius: 4,
                          background: '#FEE2E2', color: '#EF4444', fontWeight: 700,
                        }}>
                          {hop.bottleneck.toUpperCase()}
                        </span>
                      )}
                    </button>
                    {idx < trace.hops.length - 1 && (
                      <ArrowRight size={11} color="var(--ua-text-muted)" />
                    )}
                  </React.Fragment>
                );
              })}
            </div>
          </div>
        );
      })}
    </div>
  );
};
