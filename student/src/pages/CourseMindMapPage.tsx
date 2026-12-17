import { useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { ArrowLeft, CheckCircle2, Circle, Network } from 'lucide-react';
import { enrollmentAPI } from '../api/endpoints';
import { Spinner } from '../components/ui';
import type { CourseMindMap } from '../types';
import './course-mind-map.css';

export function CourseMindMapPage() {
  const { id } = useParams<{ id: string }>();
  const [selected, setSelected] = useState<string | null>(null);
  const query = useQuery({
    queryKey: ['course-mind-map', id],
    queryFn: async () => (await enrollmentAPI.mindMap(id!)).data.data as CourseMindMap,
    enabled: !!id,
    retry: false,
    staleTime: 0,
  });
  const map = query.data;
  return (
    <div className="course-map-page animate-fade-in">
      <Link to={`/courses/${encodeURIComponent(id ?? '')}`} className="btn-ghost w-fit px-0 text-sm">
        <ArrowLeft size={16} aria-hidden="true" /> Back to course
      </Link>
      <header className="course-map-heading">
        <div><p className="course-map-eyebrow"><Network size={15} aria-hidden="true" /> YOUR LEARNING MAP</p>
          <h1>Course mind map</h1>
          <p>Hover, focus, or tap a topic to see your status and last quiz score.</p>
        </div>
        {map && <span className="course-map-count">{map.completedTopics}/{map.totalTopics} topics completed</span>}
      </header>
      {query.isPending ? (
        <div className="flex justify-center py-24" role="status" aria-label="Loading mind map"><Spinner size="lg" /></div>
      ) : query.isError || !map ? (
        <section className="card p-6" role="alert">
          <h2 className="font-semibold">Mind map unavailable</h2>
          <p className="text-sm text-text-secondary my-3">This map is available only for your enrolled courses. Check your enrollment or try again.</p>
          <button className="btn-secondary" onClick={() => query.refetch()}>Try again</button>
        </section>
      ) : (
        <section className="course-map-canvas" aria-label={`${map.courseName} topic map`}>
          <div className={`course-map-root ${map.completed ? 'is-complete' : ''}`}>
            <Network size={22} aria-hidden="true" /><h2>{map.courseName}</h2>
            <span>{map.completed ? 'Course completed' : 'In progress'}</span>
          </div>
          {map.topics.length === 0 ? <p className="course-map-empty">No topics have been added yet.</p> : (
            <ul className="course-map-branches" aria-label="Course topics">
              {map.topics.map(topic => {
                const tooltipId = `topic-stat-${topic.topicId}`;
                const open = selected === topic.topicId;
                const score = typeof topic.lastScore === 'number' && Number.isFinite(topic.lastScore)
                  ? `${Number(topic.lastScore.toFixed(2))}%` : 'Not attempted';
                return (
                  <li key={topic.topicId} className="course-map-branch">
                    <div className={`course-map-topic ${topic.completed ? 'is-complete' : ''} ${open ? 'is-open' : ''}`}>
                      <button type="button" className="course-map-node" aria-describedby={tooltipId}
                        aria-expanded={open} onClick={() => setSelected(open ? null : topic.topicId)}
                        onKeyDown={event => { if (event.key === 'Escape') { setSelected(null); event.currentTarget.blur(); } }}>
                        {topic.completed ? <CheckCircle2 size={18} aria-hidden="true" /> : <Circle size={18} aria-hidden="true" />}
                        <span>{topic.name}</span>
                      </button>
                      <div id={tooltipId} role="tooltip" className="course-map-tooltip">
                        <strong>{topic.completed ? 'Completed' : 'Not completed'}</strong>
                        <span>Last quiz: {score}</span>
                      </div>
                    </div>
                  </li>
                );
              })}
            </ul>
          )}
        </section>
      )}
      {map && <p className="course-map-footnote">A topic completes after a topic quiz score above 60%. Complete all topics to complete the course.</p>}
    </div>
  );
}
