import React, { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Loader2, Sparkles, Trash2, Wand2 } from 'lucide-react';
import toast from 'react-hot-toast';
import { generativeUIAPI } from './api/generativeUI.api';
import { UIRenderer } from './renderer/UIRenderer';
import { javaMultithreadingFixture } from './fixtures/javaMultithreading';
import { Spinner } from '../../components/ui';
import type { WorkspaceDetail, WorkspaceSummary } from './types/ui.types';

export const WorkspacePage: React.FC = () => {
  const qc = useQueryClient();
  const [prompt, setPrompt] = useState('');
  const [modifyPrompt, setModifyPrompt] = useState('');
  const [selectedId, setSelectedId] = useState<string | null>(null);
  const [previewSample, setPreviewSample] = useState(false);

  const listQuery = useQuery({
    queryKey: ['generative-ui-list'],
    queryFn: generativeUIAPI.list,
  });

  const workspaces: WorkspaceSummary[] = listQuery.data?.data?.data ?? [];
  const activeId = selectedId ?? workspaces[0]?.id ?? null;

  const detailQuery = useQuery({
    queryKey: ['generative-ui-detail', activeId],
    queryFn: () => generativeUIAPI.getById(activeId!),
    enabled: !!activeId && !previewSample,
  });

  const activeWorkspace: WorkspaceDetail | undefined = detailQuery.data?.data?.data;

  const generateMutation = useMutation({
    mutationFn: (p: string) => generativeUIAPI.generate(p),
    onSuccess: (res) => {
      const created = res.data?.data;
      setPreviewSample(false);
      if (created?.id) setSelectedId(created.id);
      setPrompt('');
      qc.invalidateQueries({ queryKey: ['generative-ui-list'] });
      toast.success('Workspace generated');
    },
    onError: (err: any) => {
      toast.error(err?.response?.data?.error ?? 'Failed to generate workspace');
    },
  });

  const modifyMutation = useMutation({
    mutationFn: ({ id, text }: { id: string; text: string }) => generativeUIAPI.modify(id, text),
    onSuccess: () => {
      setModifyPrompt('');
      qc.invalidateQueries({ queryKey: ['generative-ui-detail', activeId] });
      qc.invalidateQueries({ queryKey: ['generative-ui-list'] });
      toast.success('Workspace updated (new version created)');
    },
    onError: (err: any) => {
      toast.error(err?.response?.data?.error ?? 'Failed to modify workspace');
    },
  });

  const actionMutation = useMutation({
    mutationFn: ({ id, actionId }: { id: string; actionId: string }) =>
      generativeUIAPI.executeAction(id, actionId),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['generative-ui-detail', activeId] });
      toast.success('Progress saved');
    },
    onError: (err: any) => {
      toast.error(err?.response?.data?.error ?? 'Action failed');
    },
  });

  const deleteMutation = useMutation({
    mutationFn: (id: string) => generativeUIAPI.remove(id),
    onSuccess: () => {
      if (selectedId === activeId) setSelectedId(null);
      qc.invalidateQueries({ queryKey: ['generative-ui-list'] });
      toast.success('Workspace deleted');
    },
  });

  const completedActions =
    (activeWorkspace?.state?.completedActions as Record<string, boolean> | undefined) ?? {};

  return (
    <div className="space-y-6 animate-fade-in">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold text-text-primary flex items-center gap-2">
            <Sparkles size={22} className="text-primary-500" aria-hidden="true" />
            AI Study Workspace
          </h1>
          <p className="text-sm text-text-secondary mt-1">
            Generate personalized study plans, exercises, and quizzes rendered with trusted UnlearnArc components.
          </p>
        </div>
        <button
          type="button"
          onClick={() => setPreviewSample((v) => !v)}
          className="btn-secondary text-xs"
        >
          {previewSample ? 'Back to Saved Workspaces' : 'Preview Sample Workspace'}
        </button>
      </div>

      {/* Prompt bar */}
      <form
        onSubmit={(e) => {
          e.preventDefault();
          if (prompt.trim()) generateMutation.mutate(prompt.trim());
        }}
        className="card p-4 flex flex-col sm:flex-row gap-3"
      >
        <input
          type="text"
          value={prompt}
          onChange={(e) => setPrompt(e.target.value)}
          maxLength={1000}
          placeholder="e.g. Create a 7-day Java multithreading revision plan with quizzes and exercises..."
          className="flex-1 px-3.5 py-2.5 rounded-[10px] border border-border bg-bg-soft text-sm text-text-primary placeholder:text-text-muted focus:outline-none focus:border-primary-500"
        />
        <button
          type="submit"
          disabled={generateMutation.isPending || !prompt.trim()}
          className="btn-primary text-sm shrink-0 disabled:opacity-50"
        >
          {generateMutation.isPending
            ? <><Loader2 size={15} className="animate-spin" /> Generating…</>
            : <><Wand2 size={15} /> Generate Workspace</>}
        </button>
      </form>

      {/* Workspace selector */}
      {!previewSample && workspaces.length > 0 && (
        <div className="flex flex-wrap items-center gap-2">
          {workspaces.map((ws) => (
            <div
              key={ws.id}
              className={`inline-flex items-center gap-1.5 rounded-[10px] border px-3 py-1.5 text-xs font-medium transition ${
                ws.id === activeId
                  ? 'border-primary-500 bg-primary-50 text-primary-600'
                  : 'border-border bg-surface text-text-secondary hover:border-primary-300'
              }`}
            >
              <button type="button" onClick={() => setSelectedId(ws.id)} className="text-left">
                {ws.title} <span className="opacity-60">v{ws.currentVersion}</span>
              </button>
              <button
                type="button"
                aria-label={`Delete ${ws.title}`}
                onClick={() => deleteMutation.mutate(ws.id)}
                className="text-text-muted hover:text-danger transition"
              >
                <Trash2 size={12} />
              </button>
            </div>
          ))}
        </div>
      )}

      {/* Active Workspace Renderer */}
      {previewSample ? (
        <UIRenderer specification={javaMultithreadingFixture} />
      ) : listQuery.isLoading || (activeId && detailQuery.isLoading) ? (
        <div className="flex justify-center py-16"><Spinner size="lg" /></div>
      ) : activeWorkspace ? (
        <div className="space-y-6">
          <UIRenderer
            specification={activeWorkspace.specification}
            completedActions={completedActions}
            onAction={(actionId) => actionMutation.mutate({ id: activeWorkspace.id, actionId })}
          />

          {/* Conversational modification */}
          <form
            onSubmit={(e) => {
              e.preventDefault();
              if (modifyPrompt.trim()) {
                modifyMutation.mutate({ id: activeWorkspace.id, text: modifyPrompt.trim() });
              }
            }}
            className="card p-4 flex flex-col sm:flex-row gap-3"
          >
            <input
              type="text"
              value={modifyPrompt}
              onChange={(e) => setModifyPrompt(e.target.value)}
              maxLength={1000}
              placeholder="Ask AI to adjust this workspace (e.g. 'Add more practical coding exercises, less theory')..."
              className="flex-1 px-3.5 py-2 rounded-[10px] border border-border bg-bg-soft text-sm text-text-primary placeholder:text-text-muted focus:outline-none focus:border-primary-500"
            />
            <button
              type="submit"
              disabled={modifyMutation.isPending || !modifyPrompt.trim()}
              className="btn-secondary text-xs shrink-0 disabled:opacity-50"
            >
              {modifyMutation.isPending ? 'Updating…' : 'Modify Workspace'}
            </button>
          </form>
        </div>
      ) : (
        <div className="card p-8 text-center space-y-3">
          <p className="text-sm text-text-secondary">
            No generated workspaces yet. Enter a prompt above or preview the sample Java revision workspace.
          </p>
        </div>
      )}
    </div>
  );
};
