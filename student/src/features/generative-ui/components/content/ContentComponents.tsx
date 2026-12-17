import React from 'react';
import { Code2, PlayCircle } from 'lucide-react';
import type { CodeBlockProps, MarkdownProps, VideoCardProps } from '../../types/ui.types';

/** Safe plain-text/line-formatted Markdown renderer (no raw HTML or dangerouslySetInnerHTML). */
export const Markdown: React.FC<MarkdownProps> = ({ content }) => {
  const lines = content.split('\n');
  return (
    <div className="card p-4 space-y-2 text-sm text-text-secondary leading-relaxed">
      {lines.map((line, i) => {
        const trimmed = line.trim();
        if (!trimmed) return <div key={i} className="h-1" />;
        if (trimmed.startsWith('### ')) {
          return <h4 key={i} className="text-sm font-semibold text-text-primary">{trimmed.slice(4)}</h4>;
        }
        if (trimmed.startsWith('## ')) {
          return <h3 key={i} className="text-base font-semibold text-text-primary">{trimmed.slice(3)}</h3>;
        }
        if (trimmed.startsWith('# ')) {
          return <h2 key={i} className="text-lg font-bold text-text-primary">{trimmed.slice(2)}</h2>;
        }
        if (trimmed.startsWith('- ') || trimmed.startsWith('* ')) {
          return (
            <div key={i} className="flex items-start gap-2 pl-2">
              <span className="text-primary-500 mt-1">•</span>
              <span>{trimmed.slice(2)}</span>
            </div>
          );
        }
        return <p key={i}>{trimmed}</p>;
      })}
    </div>
  );
};

export const CodeBlock: React.FC<CodeBlockProps> = ({ title, language, code }) => (
  <div className="card overflow-hidden">
    <div className="flex items-center justify-between px-4 py-2 bg-surface-soft border-b border-border text-xs">
      <span className="font-semibold text-text-primary flex items-center gap-1.5">
        <Code2 size={14} className="text-primary-500" aria-hidden="true" />
        {title ?? language}
      </span>
      <span className="uppercase text-[10px] font-mono text-text-muted">{language}</span>
    </div>
    <pre className="p-4 text-xs font-mono text-text-primary overflow-x-auto bg-bg-soft leading-relaxed">
      <code>{code}</code>
    </pre>
  </div>
);

export const VideoCard: React.FC<VideoCardProps> = ({ title, description, videoId }) => (
  <a
    href={`https://www.youtube.com/watch?v=${encodeURIComponent(videoId)}`}
    target="_blank"
    rel="noreferrer"
    className="card p-4 flex items-start gap-3 hover:border-primary-300 transition group"
  >
    <div className="w-10 h-10 rounded-[10px] bg-primary-50 text-primary-500 flex items-center justify-center shrink-0">
      <PlayCircle size={20} aria-hidden="true" />
    </div>
    <div className="min-w-0">
      <h4 className="text-sm font-semibold text-text-primary group-hover:text-primary-500 transition">{title}</h4>
      {description && <p className="text-xs text-text-secondary mt-1">{description}</p>}
      <p className="text-[11px] text-text-muted mt-1">Watch on YouTube</p>
    </div>
  </a>
);
