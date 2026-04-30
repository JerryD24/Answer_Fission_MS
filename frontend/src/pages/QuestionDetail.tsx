import { FormEvent, useCallback, useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import api from '../api';
import { useAuth } from '../auth';

type Question = {
  id: number;
  title: string;
  body: string;
  authorId: number;
  tags: string | null;
  createdAt: string;
};

type Answer = {
  id: number;
  questionId: number;
  authorId: number;
  body: string;
  createdAt: string;
};

type VoteStats = {
  targetType: string;
  targetId: number;
  upvotes: number;
  downvotes: number;
  myVote: number | null;
};

export default function QuestionDetail() {
  const { id } = useParams<{ id: string }>();
  const { token, userId } = useAuth();
  const [q, setQ] = useState<Question | null>(null);
  const [answers, setAnswers] = useState<Answer[]>([]);
  const [qVotes, setQVotes] = useState<VoteStats | null>(null);
  const [answerVotes, setAnswerVotes] = useState<Record<number, VoteStats>>({});
  const [body, setBody] = useState('');
  const [err, setErr] = useState<string | null>(null);

  const loadAll = useCallback(async () => {
    if (!id) return;
    const [qr, ar] = await Promise.all([
      api.get<Question>(`/api/questions/${id}`),
      api.get<Answer[]>(`/api/answers/question/${id}`),
    ]);
    setQ(qr.data);
    setAnswers(ar.data);

    const qs = await api.get<VoteStats>(`/api/reviews/votes/QUESTION/${id}`, {
      headers: token ? { Authorization: `Bearer ${token}` } : {},
    });
    setQVotes(qs.data);

    const map: Record<number, VoteStats> = {};
    for (const a of ar.data) {
      const vs = await api.get<VoteStats>(`/api/reviews/votes/ANSWER/${a.id}`, {
        headers: token ? { Authorization: `Bearer ${token}` } : {},
      });
      map[a.id] = vs.data;
    }
    setAnswerVotes(map);
  }, [id, token]);

  useEffect(() => {
    loadAll().catch((e) => setErr(e.message ?? 'Load failed'));
  }, [loadAll]);

  async function submitAnswer(e: FormEvent) {
    e.preventDefault();
    if (!id || !body.trim()) return;
    setErr(null);
    try {
      await api.post('/api/answers', { questionId: Number(id), body: body.trim() });
      setBody('');
      await loadAll();
    } catch {
      setErr('Could not post answer.');
    }
  }

  async function voteQuestion(value: number) {
    if (!id || !token) return;
    try {
      await api.post(
        '/api/reviews/votes',
        { targetType: 'QUESTION', targetId: Number(id), value },
        { headers: { Authorization: `Bearer ${token}` } }
      );
      await loadAll();
    } catch {
      setErr('Vote failed.');
    }
  }

  async function voteAnswer(answerId: number, value: number) {
    if (!token) return;
    try {
      await api.post(
        '/api/reviews/votes',
        { targetType: 'ANSWER', targetId: answerId, value },
        { headers: { Authorization: `Bearer ${token}` } }
      );
      await loadAll();
    } catch {
      setErr('Vote failed.');
    }
  }

  if (!id) return null;
  if (!q) return <p>Loading…</p>;

  const qScore = (qVotes?.upvotes ?? 0) - (qVotes?.downvotes ?? 0);

  return (
    <div className="stack">
      <article className="card">
        <div className="vote-row">
          <div className="vote-btns">
            {token && (
              <>
                <button type="button" className="btn-sm btn-ghost" onClick={() => voteQuestion(1)} title="Upvote">
                  ▲
                </button>
                <strong>{qScore}</strong>
                <button type="button" className="btn-sm btn-ghost" onClick={() => voteQuestion(-1)} title="Downvote">
                  ▼
                </button>
                {qVotes?.myVote != null && (
                  <button type="button" className="btn-sm" onClick={() => voteQuestion(0)} title="Remove vote">
                    ✕
                  </button>
                )}
              </>
            )}
            {!token && <strong>{qScore}</strong>}
          </div>
          <div style={{ flex: 1 }}>
            <h2 style={{ marginTop: 0 }}>{q.title}</h2>
            <div className="meta">
              Author #{q.authorId} · {new Date(q.createdAt).toLocaleString()}
              {userId === q.authorId ? ' · yours' : ''}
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
            <div style={{ marginTop: '1rem', whiteSpace: 'pre-wrap' }}>{q.body}</div>
          </div>
        </div>
      </article>

      <h3>{answers.length} answers</h3>
      {answers.map((a) => {
        const av = answerVotes[a.id];
        const score = (av?.upvotes ?? 0) - (av?.downvotes ?? 0);
        return (
          <article key={a.id} className="card">
            <div className="vote-row">
              <div className="vote-btns">
                {token && (
                  <>
                    <button type="button" className="btn-sm btn-ghost" onClick={() => voteAnswer(a.id, 1)}>
                      ▲
                    </button>
                    <strong>{score}</strong>
                    <button type="button" className="btn-sm btn-ghost" onClick={() => voteAnswer(a.id, -1)}>
                      ▼
                    </button>
                    {av?.myVote != null && (
                      <button type="button" className="btn-sm" onClick={() => voteAnswer(a.id, 0)}>
                        ✕
                      </button>
                    )}
                  </>
                )}
                {!token && <strong>{score}</strong>}
              </div>
              <div style={{ flex: 1 }}>
                <div className="meta">
                  Author #{a.authorId} · {new Date(a.createdAt).toLocaleString()}
                </div>
                <div style={{ whiteSpace: 'pre-wrap' }}>{a.body}</div>
              </div>
            </div>
          </article>
        );
      })}

      {token ? (
        <form className="card" onSubmit={submitAnswer}>
          <h3>Your answer</h3>
          <div className="form-group">
            <textarea rows={6} value={body} onChange={(e) => setBody(e.target.value)} required />
          </div>
          {err && <p className="error">{err}</p>}
          <button type="submit" className="btn">
            Post answer
          </button>
        </form>
      ) : (
        <p className="card">Log in to post an answer or vote.</p>
      )}
    </div>
  );
}
