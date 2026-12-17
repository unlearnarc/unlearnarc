import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { userAuthAPI } from '../../api/endpoints';
import { useLearningDays } from './useLearningDays';
import toast from 'react-hot-toast';

export function LearningJournal() {
  const { t } = useTranslation();
  const query = useLearningDays();
  const [reflection, setReflection] = useState('');
  const [busy, setBusy] = useState(false);
  async function save(rest: boolean) {
    setBusy(true);
    try {
      await userAuthAPI.saveLearningDay(rest, reflection.trim());
      await query.refetch({ throwOnError: true });
      toast.success(t('learningJournal.saved', 'Today is saved. Your progress stays with you.'));
    } catch { toast.error(t('learningJournal.error', 'Could not save your day. Please try again.')); }
    finally { setBusy(false); }
  }
  const days = query.data ?? [];
  return <section className="card space-y-3" aria-labelledby="learning-journal-title">
    <h2 id="learning-journal-title">{t('learningJournal.title', 'Days you learned something')}</h2>
    <p className="text-sm text-text-secondary">{t('learningJournal.hint', 'Record a concept, discovery, or team contribution. Rest days are welcome: your total never resets. Entries use the server calendar date; saving again replaces today’s entry.')}</p>
    {query.isError ? <div role="alert">{t('learningJournal.loadError', 'Could not load your journal.')} <button className="btn-secondary" onClick={() => void query.refetch()}>{t('common.retry', 'Retry')}</button></div> : query.isPending ? <p role="status">{t('common.loading')}</p> : <p role="status">{t('learningJournal.total', { defaultValue: '{{count}} learning days recorded in the last 400 days', count: days.filter(d => !d.restDay).length })}</p>}
    <label className="block text-sm" htmlFor="learning-reflection">{t('learningJournal.prompt', 'What did you learn today?')}</label>
    <textarea id="learning-reflection" className="w-full rounded-lg border border-border bg-surface p-2" maxLength={500} rows={3} value={reflection} onChange={event => setReflection(event.target.value)} />
    <div className="flex flex-wrap gap-2">
      <button type="button" className="btn-primary" disabled={busy || !reflection.trim()} onClick={() => void save(false)}>{t('learningJournal.record', 'Save learning day')}</button>
      <button type="button" className="btn-secondary" disabled={busy} onClick={() => void save(true)}>{t('learningJournal.rest', 'Take a rest day')}</button>
    </div>
    <p className="text-xs text-text-secondary">{t('learningJournal.private', 'Your journal is private and is not included in shared profiles. Rest does not earn points or change legacy visit streaks.')}</p>
    <ol className="space-y-2 max-h-64 overflow-y-auto" aria-label={t('learningJournal.history', 'Learning and rest calendar')}>
      {[...days].reverse().map(day => <li key={day.date} className="rounded-lg border border-border p-2 text-sm">
        <time dateTime={day.date}>{day.date}</time> — <strong>{day.restDay ? t('learningJournal.restLabel', 'Rest day') : t('learningJournal.learned', 'Learned something')}</strong>
        {day.reflection && <p className="whitespace-pre-wrap break-words">{day.reflection}</p>}
      </li>)}
    </ol>
  </section>;
}
