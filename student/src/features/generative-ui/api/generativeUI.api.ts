import api from '../../../api/client';
import type { WorkspaceDetail, WorkspaceSummary } from '../types/ui.types';

export const generativeUIAPI = {
  list: () => api.get<{ data: WorkspaceSummary[] }>('/generative-ui'),
  getById: (id: string) => api.get<{ data: WorkspaceDetail }>(`/generative-ui/${id}`),
  generate: (prompt: string, workspaceId?: string) =>
    api.post<{ data: WorkspaceDetail }>('/generative-ui/generate', { prompt, workspaceId }),
  modify: (id: string, prompt: string) =>
    api.post<{ data: WorkspaceDetail }>(`/generative-ui/${id}/modify`, { prompt }),
  executeAction: (id: string, actionId: string) =>
    api.post<{ data: WorkspaceDetail }>(`/generative-ui/${id}/actions/${actionId}`, {}),
  remove: (id: string) => api.delete(`/generative-ui/${id}`),
};
