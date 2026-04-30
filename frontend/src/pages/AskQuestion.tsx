import { FormEvent, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../api';

export default function AskQuestion() {
  const nav = useNavigate();
  const [title, setTitle] = useState('');
  const [body, setBody] = useState('');
  const [tags, setTags] = useState('');
  const [err, setErr] = useState<string | null>(null);

  async function onSubmit(e: FormEvent) {
    e.preventDefault();
    setErr(null);
    try {
      const { data } = await api.post<{ id: number }>('/api/questions', {
        title,
        body,
        tags: tags || undefined,
      });
      nav(`/questions/${data.id}`);
    } catch (ex: unknown) {
      setErr('Failed to post question. Are you logged in?');
      console.error(ex);
    }
  }

  return (
    <div className="card">
      <h2>Ask a question</h2>
      <form onSubmit={onSubmit}>
        <div className="form-group">
          <label htmlFor="title">Title</label>
          <input id="title" value={title} onChange={(e) => setTitle(e.target.value)} required maxLength={500} />
        </div>
        <div className="form-group">
          <label htmlFor="body">Body</label>
          <textarea id="body" rows={10} value={body} onChange={(e) => setBody(e.target.value)} required />
        </div>
        <div className="form-group">
          <label htmlFor="tags">Tags (comma-separated)</label>
          <input id="tags" value={tags} onChange={(e) => setTags(e.target.value)} placeholder="java, spring" />
        </div>
        {err && <p className="error">{err}</p>}
        <button type="submit" className="btn">
          Post question
        </button>
      </form>
    </div>
  );
}
