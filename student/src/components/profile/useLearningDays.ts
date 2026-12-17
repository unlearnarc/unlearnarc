import { useQuery } from '@tanstack/react-query';
import { userAuthAPI } from '../../api/endpoints';
import { useAuth } from '../../context/AuthContext';

export interface LearningDay { date: string; restDay: boolean; reflection: string }
export function useLearningDays() {
  const { user } = useAuth();
  return useQuery({ queryKey: ['learning-days', user?.id], enabled: !!user?.id,
    queryFn: () => userAuthAPI.learningDays().then(r => r.data.data as LearningDay[]) });
}
