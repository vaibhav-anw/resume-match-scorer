export type Recommendation = 'STRONG_MATCH' | 'POTENTIAL_MATCH' | 'NOT_A_MATCH';

export interface MatchResult {
  overallScore: number;
  recommendation: Recommendation;
  summary: string;
  matchedSkills: string[];
  missingSkills: string[];
  strengths: string[];
  concerns: string[];
  interviewQuestions: string[];
}

interface ApiError {
  message?: string;
}

export async function requestMatch(resume: File, jobDescription: string): Promise<MatchResult> {
  const formData = new FormData();
  formData.append('resume', resume);
  formData.append('jobDescription', jobDescription);

  const baseUrl = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080';
  const response = await fetch(`${baseUrl}/api/v1/matches`, {
    method: 'POST',
    body: formData,
  });

  if (!response.ok) {
    const error = (await response.json().catch(() => ({}))) as ApiError;
    throw new Error(error.message ?? 'The assessment could not be completed.');
  }

  return response.json() as Promise<MatchResult>;
}
