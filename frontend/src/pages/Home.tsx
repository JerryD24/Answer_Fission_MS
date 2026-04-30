import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../api';

type Question = {
  id: number;
  title: string;
  body: string;
  authorId: number;
  tags: string | null;
  createdAt: string;
};

type PageResponse = {
  content: Question[];
  totalElements: number;
  totalPages: number;
  number: number;
};

export default function Home() {
  const [data, setData] = useState<PageResponse | null>(null);
  const [err, setErr] = useState<string | null>(null);

  useEffect(() => {
    api
      .get<PageResponse>('/api/questions?size=20&sort=createdAt,desc')
      .then((r) => setData(r.data))
      .catch((e) => setErr(e.response?.data?.message ?? 'Failed to load questions'));
  }, []);

  if (err) return <p className="error">{err}</p>;
  if (!data) return <p>Loading…</p>;

  return (
    <div className="stack">
      <h2 style={{ marginTop: 0 }}>All questions</h2>
      {data.content.length === 0 && <p>No questions yet. Be the first to ask.</p>}
      {data.content.map((q) => (
        <article key={q.id} className="card">
          <Link to={`/questions/${q.id}`}>
            <strong>{q.title}</strong>
          </Link>
          <div className="meta">
            Author #{q.authorId} · {new Date(q.createdAt).toLocaleString()}
          </div>
          {q.tags && (
            <div>
              {q.tags.split(',').map((t) => (
                <span key={t} className="tag">
                  {t.trim()}
                </span>
              ))}
            </div>
          )}
        </article>
      ))}
    </div>
  );
}
