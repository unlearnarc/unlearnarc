import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import { ArrowUpRight, CheckCircle2, HelpCircle, XCircle } from 'lucide-react';
import { clsx } from 'clsx';
import type { McqProps, QuizProps } from '../../types/ui.types';

export const Mcq: React.FC<McqProps> = ({ question, options, correctIndex, explanation }) => {
  const [selected, setSelected] = useState<number | null>(null);
  const answered = selected !== null;

  return (
    <div className="card p-4 space-y-3">
      <p className="text-sm font-semibold text-text-primary">{question}</p>
      <div className="space-y-2">
        {options.map((opt, idx) => {
          const isChoice = selected === idx;
          const isRight = idx === correctIndex;
          return (
            <button
              key={idx}
              type="button"
              disabled={answered}
              onClick={() => setSelected(idx)}
              className={clsx(
                'w-full text-left px-3.5 py-2.5 rounded-[8px] border text-xs font-medium transition flex items-center justify-between gap-2',
                !answered && 'border-border bg-bg-soft hover:border-primary-300',
                answered && isRight && 'border-success bg-success/10 text-success',
                answered && isChoice && !isRight && 'border-danger bg-danger-soft text-danger',
                answered && !isChoice && !isRight && 'border-border opacity-60',
              )}
            >
              <span>{opt}</span>
              {answered && isRight && <CheckCircle2 size={15} aria-hidden="true" />}
              {answered && isChoice && !isRight && <XCircle size={15} aria-hidden="true" />}
            </button>
          );
        })}
      </div>
      {answered && explanation && (
        <p className="text-xs text-text-secondary bg-surface-soft rounded-[8px] p-2.5">{explanation}</p>
      )}
    </div>
  );
};

export const Quiz: React.FC<QuizProps & { onAction?: (actionId: string) => void }> = ({
  title = 'Knowledge Check',
  questions,
  actionId,
  link,
  onAction,
}) => {
  const [answers, setAnswers] = useState<Record<string, number>>({});
  const [submitted, setSubmitted] = useState(false);
  const score = questions.reduce((acc, q) => acc + (answers[q.id] === q.correctIndex ? 1 : 0), 0);

  const handleSubmit = () => {
    setSubmitted(true);
    if (actionId && onAction) onAction(actionId);
  };

  return (
    <div className="card p-5 space-y-4">
      <div className="flex items-center justify-between gap-2">
        <div className="flex items-center gap-2">
          <HelpCircle size={18} className="text-primary-500" aria-hidden="true" />
          <h3 className="text-base font-semibold text-text-primary">{title}</h3>
        </div>
        <div className="flex items-center gap-2">
          <span className="text-xs text-text-muted">{questions.length} questions</span>
          {link && (
            <Link to={link} className="btn-secondary text-xs py-1 px-2.5 inline-flex items-center gap-1">
              Take Real Quiz <ArrowUpRight size={13} aria-hidden="true" />
            </Link>
          )}
        </div>
      </div>

      <div className="space-y-4">
        {questions.map((q, qi) => (
          <div key={q.id} className="space-y-2">
            <p className="text-sm font-medium text-text-primary">
              {qi + 1}. {q.question}
            </p>
            <div className="space-y-1.5">
              {q.options.map((opt, oi) => {
                const chosen = answers[q.id] === oi;
                const correct = oi === q.correctIndex;
                return (
                  <button
                    key={oi}
                    type="button"
                    disabled={submitted}
                    onClick={() => setAnswers((prev) => ({ ...prev, [q.id]: oi }))}
                    className={clsx(
                      'w-full text-left px-3 py-2 rounded-[8px] border text-xs transition',
                      !submitted && chosen && 'border-primary-500 bg-primary-50 text-primary-600 font-semibold',
                      !submitted && !chosen && 'border-border bg-bg-soft hover:border-primary-300',
                      submitted && correct && 'border-success bg-success/10 text-success font-semibold',
                      submitted && chosen && !correct && 'border-danger bg-danger-soft text-danger',
                    )}
                  >
                    {opt}
                  </button>
                );
              })}
            </div>
            {submitted && q.explanation && (
              <p className="text-xs text-text-secondary pl-1">{q.explanation}</p>
            )}
          </div>
        ))}
      </div>

      <div className="flex items-center justify-between pt-2 border-t border-border">
        {submitted ? (
          <p className="text-sm font-semibold text-text-primary">
            Score: {score} / {questions.length}
          </p>
        ) : (
          <button
            type="button"
            onClick={handleSubmit}
            disabled={Object.keys(answers).length < questions.length}
            className="btn-primary text-xs disabled:opacity-50"
          >
            Submit Quiz
          </button>
        )}
      </div>
    </div>
  );
};
