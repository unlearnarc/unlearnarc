import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { useAuth } from '../../context/AuthContext';
import { userAuthAPI } from '../../api/endpoints';
import toast from 'react-hot-toast';

export function LearningPreferences() {
  const { user, updateUser } = useAuth();
  const { t } = useTranslation();
  const [busy, setBusy] = useState(false);
  const focused = user?.focusOwnProgress === true;
  async function toggle() {
    setBusy(true);
    try {
      const response = await userAuthAPI.updateLearningPreferences(!focused);
      updateUser({ focusOwnProgress: response.data.data.focusOwnProgress });
      if (!focused) toast.dismiss(`rank-change-${user?.id}`);
    } catch { toast.error(t('learningPreferences.error', 'Could not save your preference. Please try again.')); }
    finally { setBusy(false); }
  }
  return <section className="card space-y-3" aria-labelledby="learning-preferences-title">
    <h2 id="learning-preferences-title">{t('learningPreferences.title', 'Your learning experience')}</h2>
    <button type="button" className="btn-secondary" role="switch" aria-checked={focused} disabled={busy} onClick={() => void toggle()}>
      {t('learningPreferences.focus', 'Focus on my own progress')}
    </button>
    <p className="text-sm text-text-secondary">{t('learningPreferences.description', 'When enabled, the leaderboard and rank alerts are hidden. Turn it off to opt into competition. Your points, practice results, and profile-sharing choice stay unchanged. This does not remove your existing leaderboard entry or public profile link.')}</p>
  </section>;
}
