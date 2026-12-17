import api from './client';

export interface SkillOption { id: string; name: string; level: string }
export interface Person { id: string; name: string; profileToken?: string | null }
export interface Idea { id: string; title: string; description: string; goal: string; status: string; owner: Person; skills: SkillOption[]; createdAt: string }
export interface CollaborationProfile { available: boolean; skillIds: string[] }
export interface IdeaInput { title: string; description: string; goal: string; skillIds: string[] }
export interface Member { id: string; person: Person; status: string; message: string }
export interface IdeaDetail { idea: Idea; owner: boolean; teamMember: boolean; myRequest?: string | null; members: Member[] }
export interface TeamUpdate { id: string; author: Person; body: string; link?: string | null; createdAt: string }
export interface CollaborationNotification { id: string; ideaId: string; message: string; seen: boolean; createdAt: string }
export interface Page<T> { content: T[]; last: boolean; totalElements: number }
const base = '/collaborate';
export const collaborationAPI = {
  profile: async (): Promise<CollaborationProfile> => (await api.get(`${base}/profile`)).data.data,
  saveProfile: async (p: CollaborationProfile) => (await api.put(`${base}/profile`, p)).data.data,
  ideas: async (params: { status?: string; skill?: string; mine?: boolean; page?: number }): Promise<Page<Idea>> => (await api.get(`${base}/ideas`, { params })).data.data,
  create: async (p: IdeaInput): Promise<Idea> => (await api.post(`${base}/ideas`, p)).data.data,
  detail: async (id: string): Promise<IdeaDetail> => (await api.get(`${base}/ideas/${id}`)).data.data,
  join: async (id: string, message: string) => api.post(`${base}/ideas/${id}/requests`, { message }),
  decide: async (id: string, memberId: string, status: string) => api.put(`${base}/ideas/${id}/requests/${memberId}`, { status }),
  status: async (id: string, status: string) => api.put(`${base}/ideas/${id}/status`, { status }),
  updates: async (id: string, page = 0): Promise<Page<TeamUpdate>> => (await api.get(`${base}/ideas/${id}/updates`, { params: { page } })).data.data,
  addUpdate: async (id: string, body: string, link: string) => api.post(`${base}/ideas/${id}/updates`, { body, link }),
  notifications: async (page = 0): Promise<Page<CollaborationNotification>> => (await api.get(`${base}/notifications`, { params: { page } })).data.data,
  unread: async (): Promise<number> => (await api.get(`${base}/notifications/unread`)).data.data,
  read: async (id: string) => api.put(`${base}/notifications/${id}/read`),
};
