import { ChangeEvent, DragEvent, FormEvent, useState } from 'react';
import { MatchResult, Recommendation, requestMatch } from './types';

const ACCEPTED_TYPES = '.pdf,.docx,.txt';

const recommendationCopy: Record<Recommendation, { label: string; tone: string }> = {
  STRONG_MATCH: { label: 'Strong match', tone: 'positive' },
  POTENTIAL_MATCH: { label: 'Potential match', tone: 'caution' },
  NOT_A_MATCH: { label: 'Limited match', tone: 'neutral' },
};

function InsightList({ title, items, tone = 'default' }: { title: string; items: string[]; tone?: 'default' | 'warning' }) {
  return (
    <section className={`insight-card ${tone}`}>
      <h3>{title}</h3>
      {items.length ? (
        <ul>
          {items.map((item) => <li key={item}>{item}</li>)}
        </ul>
      ) : (
        <p className="empty-copy">No notable items found.</p>
      )}
    </section>
  );
}

export default function App() {
  const [resume, setResume] = useState<File | null>(null);
  const [jobDescription, setJobDescription] = useState('');
  const [result, setResult] = useState<MatchResult | null>(null);
  const [error, setError] = useState('');
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [isDragging, setIsDragging] = useState(false);

  const chooseFile = (file?: File) => {
    if (!file) return;
    const extension = file.name.split('.').pop()?.toLowerCase();
    if (!extension || !['pdf', 'docx', 'txt'].includes(extension)) {
      setError('Please choose a PDF, DOCX, or TXT resume.');
      return;
    }
    if (file.size > 10 * 1024 * 1024) {
      setError('Resume files must be 10 MB or smaller.');
      return;
    }
    setResume(file);
    setError('');
  };

  const onFileChange = (event: ChangeEvent<HTMLInputElement>) => chooseFile(event.target.files?.[0]);

  const onDrop = (event: DragEvent<HTMLLabelElement>) => {
    event.preventDefault();
    setIsDragging(false);
    chooseFile(event.dataTransfer.files[0]);
  };

  const submit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setError('');
    setResult(null);
    if (!resume) {
      setError('Upload a resume before scoring the match.');
      return;
    }
    if (!jobDescription.trim()) {
      setError('Paste the job description before scoring the match.');
      return;
    }

    setIsSubmitting(true);
    try {
      setResult(await requestMatch(resume, jobDescription.trim()));
    } catch (requestError) {
      setError(requestError instanceof Error ? requestError.message : 'The assessment could not be completed.');
    } finally {
      setIsSubmitting(false);
    }
  };

  const recommendation = result ? recommendationCopy[result.recommendation] : null;

  return (
    <main>
      <header className="site-header">
        <a className="brand" href="/" aria-label="MatchLens home"><span>✦</span> MatchLens</a>
        <p>Evidence-led resume matching</p>
      </header>

      <section className="hero">
        <p className="eyebrow">AI-powered candidate review</p>
        <h1>See the signal behind<br />every application.</h1>
        <p className="hero-copy">Upload a resume and paste the role. MatchLens highlights relevant evidence, gaps, and useful interview prompts—without judging personal characteristics.</p>
      </section>

      <form className="assessment-form" onSubmit={submit}>
        <section className="form-panel">
          <div className="step-heading"><span>01</span><div><h2>Upload a resume</h2><p>PDF, DOCX, or TXT · up to 10 MB</p></div></div>
          <label
            className={`dropzone ${isDragging ? 'dragging' : ''} ${resume ? 'has-file' : ''}`}
            onDragEnter={() => setIsDragging(true)}
            onDragOver={(event) => event.preventDefault()}
            onDragLeave={() => setIsDragging(false)}
            onDrop={onDrop}
          >
            <input type="file" accept={ACCEPTED_TYPES} onChange={onFileChange} />
            <span className="upload-icon">↥</span>
            {resume ? <><strong>{resume.name}</strong><small>{(resume.size / 1024).toFixed(0)} KB · choose another file to replace it</small></> : <><strong>Drop resume here</strong><small>or browse from your computer</small></>}
          </label>
        </section>

        <section className="form-panel">
          <div className="step-heading"><span>02</span><div><h2>Add the job description</h2><p>Include responsibilities, must-have skills, and experience.</p></div></div>
          <textarea
            value={jobDescription}
            onChange={(event) => setJobDescription(event.target.value)}
            placeholder="Paste the full job description here…"
            maxLength={30000}
          />
          <div className="textarea-footer"><span>Personal characteristics are excluded from the assessment.</span><span>{jobDescription.length.toLocaleString()} / 30,000</span></div>
        </section>

        {error && <p className="error-message" role="alert">{error}</p>}
        <button className="submit-button" type="submit" disabled={isSubmitting}>
          {isSubmitting ? 'Analysing match…' : 'Score the match'} <span aria-hidden="true">→</span>
        </button>
      </form>

      {result && recommendation && (
        <section className="results" aria-live="polite">
          <div className="results-heading"><div><p className="eyebrow">Match assessment</p><h2>Candidate fit, at a glance.</h2></div><span className={`recommendation ${recommendation.tone}`}>{recommendation.label}</span></div>
          <div className="score-and-summary">
            <div className="score-orb" style={{ '--score': `${result.overallScore}%` } as React.CSSProperties}><div><strong>{result.overallScore}</strong><span>/ 100</span></div></div>
            <p>{result.summary}</p>
          </div>
          <div className="skill-columns">
            <InsightList title="Matched skills" items={result.matchedSkills} />
            <InsightList title="Skills to probe" items={result.missingSkills} tone="warning" />
          </div>
          <div className="insight-grid">
            <InsightList title="Evidence of fit" items={result.strengths} />
            <InsightList title="Considerations" items={result.concerns} tone="warning" />
            <InsightList title="Interview prompts" items={result.interviewQuestions} />
          </div>
        </section>
      )}

      <footer>MatchLens assesses explicit role-relevant evidence. It is a decision-support tool, not an automated hiring decision.</footer>
    </main>
  );
}
