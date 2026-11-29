import { useCallback, useEffect, useRef, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import {
  ArrowLeft, CalendarDays, Camera, CheckCircle2, Clock, ExternalLink, Loader2, Lock, Send, X, XCircle,
} from 'lucide-react';
import { toast } from 'sonner';
import {
  TYPE_LABELS, formatDate, studentActivities, type ActivityDTO, type SubmissionDTO,
} from '../../../services/activityService';
import { ACCEPTED_FILE_TYPES, MAX_FILE_SIZE_MB } from '../../../services/fileService';
import { AttachmentList, AttachmentsHeader } from '../../shared/Attachments';
import { DetailSkeleton } from '../../shared/Skeletons';
import { TypeBadge, errorText, inputClass } from '../../shared/activityUi';

export function StudentActivityView() {
  const { activityId = '' } = useParams<{ activityId: string }>();
  const navigate = useNavigate();
  const [activity, setActivity] = useState<ActivityDTO | null>(null);
  const [submission, setSubmission] = useState<SubmissionDTO | null | undefined>(undefined);

  const load = useCallback(async () => {
    try {
      const [a, s] = await Promise.all([studentActivities.getActivity(activityId), studentActivities.mySubmission(activityId)]);
      setActivity(a);
      setSubmission(s ?? null);
    } catch (error) {
      toast.error(errorText(error));
      navigate('/student/activities');
    }
  }, [activityId, navigate]);

  useEffect(() => { void load(); }, [load]);

  if (!activity || submission === undefined) return <div className="p-4 lg:p-6 max-w-4xl mx-auto"><DetailSkeleton /></div>;

  const canSubmit = !activity.locked && !activity.closed;
  const onSubmitted = (s: SubmissionDTO) => {
    setSubmission(s);
    if (s.status === 'GRADED') toast.success(`Concluído! ${s.score}/${s.maxScore} pontos`);
    else toast.success('Entrega enviada! Aguarde a correção do professor.');
  };

  return (
    <div className="p-4 lg:p-6 max-w-4xl mx-auto space-y-5">
      <button onClick={() => navigate(`/student/activities/topic/${activity.topicId}`)} className="inline-flex items-center gap-2 text-sm text-[#6B7280] hover:text-[#111827]">
        <ArrowLeft className="w-4 h-4" /> {activity.topicTitle}
      </button>

      <header className="bg-white rounded-2xl border border-gray-100 p-5 space-y-2">
        <div className="flex flex-wrap items-center gap-2">
          <TypeBadge type={activity.type} label={TYPE_LABELS[activity.type]} />
          {activity.weeklyReview && <span className="text-xs px-2 py-0.5 rounded-lg bg-[#EEF0FB] text-[#081774] inline-flex items-center gap-1"><CalendarDays className="w-3 h-3" /> Revisão semanal</span>}
          {activity.maxScore > 0 && <span className="text-xs font-bold text-[#B45309]">{activity.maxScore} pts</span>}
        </div>
        <h1 className="text-2xl font-bold text-[#111827]">{activity.title}</h1>
        {(activity.availableAt || activity.dueDate) && (
          <div className="text-xs text-[#6B7280]">
            {activity.availableAt && `Início: ${formatDate(activity.availableAt)}`}
            {activity.availableAt && activity.dueDate && ' · '}
            {activity.dueDate && <strong className="text-gray-700">Prazo: {formatDate(activity.dueDate)}</strong>}
          </div>
        )}
        {activity.instructions && <p className="text-sm text-[#374151] whitespace-pre-wrap">{activity.instructions}</p>}
      </header>

      {activity.locked && <Notice icon={Lock} text={`Esta atividade abre em ${formatDate(activity.availableAt)}.`} />}
      {activity.closed && !submission && <Notice icon={Clock} text="O prazo desta atividade encerrou." tone="red" />}

      {!activity.locked && (
        <>
          <Material activity={activity} />
          {submission && <SubmissionResult submission={submission} />}
          {activity.type === 'QUIZ' || activity.type === 'KNOWLEDGE_TEST' ? (
            canSubmit && !(activity.type === 'KNOWLEDGE_TEST' && submission) && (
              <QuizForm activity={activity} retake={Boolean(submission)} onSubmitted={onSubmitted} />
            )
          ) : activity.type === 'WRITING_EXERCISE' || activity.type === 'NOTEBOOK_EXERCISE' ? (
            canSubmit && submission?.status !== 'GRADED' && (
              <ExerciseForm activity={activity} submission={submission} onSubmitted={onSubmitted} />
            )
          ) : (
            canSubmit && !submission && <CompleteButton activity={activity} onSubmitted={onSubmitted} />
          )}
        </>
      )}
    </div>
  );
}

function Notice({ icon: Icon, text, tone = 'gray' }: { icon: typeof Lock; text: string; tone?: 'gray' | 'red' }) {
  return (
    <div className={`rounded-2xl p-4 text-sm flex items-center gap-2 ${tone === 'red' ? 'bg-[#FEF2F2] text-[#991B1B]' : 'bg-white border border-gray-100 text-[#6B7280]'}`}>
      <Icon className="w-4 h-4" /> {text}
    </div>
  );
}

function Material({ activity }: { activity: ActivityDTO }) {
  const hasMaterial = activity.content || activity.embedUrl || activity.externalUrl || activity.attachments.length > 0;
  if (!hasMaterial) return null;
  return (
    <section className="bg-white rounded-2xl border border-gray-100 p-5 space-y-4">
      {activity.embedUrl && (
        <div className="aspect-video rounded-xl overflow-hidden bg-black">
          <iframe src={activity.embedUrl} title={activity.title} className="w-full h-full" loading="lazy"
                  allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; fullscreen" allowFullScreen />
        </div>
      )}
      {!activity.embedUrl && activity.externalUrl && (
        <a href={activity.externalUrl} target="_blank" rel="noopener noreferrer"
           className="flex items-center justify-center gap-2 w-full py-4 rounded-xl text-white font-semibold"
           style={{ background: activity.type === 'WORDWALL_GAME' ? 'linear-gradient(135deg,#F97316,#FB923C)' : 'linear-gradient(135deg,#8B5CF6,#A78BFA)' }}>
          <ExternalLink className="w-5 h-5" /> {activity.type === 'WORDWALL_GAME' ? 'Abrir o jogo no Wordwall' : 'Abrir o vídeo'}
        </a>
      )}
      {activity.content && <div className="text-sm text-[#374151] leading-relaxed whitespace-pre-wrap">{activity.content}</div>}
      {activity.attachments.length > 0 && (
        <div className="space-y-1.5">
          <AttachmentsHeader count={activity.attachments.length} />
          <AttachmentList attachments={activity.attachments} />
        </div>
      )}
    </section>
  );
}

function CompleteButton({ activity, onSubmitted }: { activity: ActivityDTO; onSubmitted: (s: SubmissionDTO) => void }) {
  const [busy, setBusy] = useState(false);
  const label = activity.type === 'WORDWALL_GAME' ? 'Concluí o jogo' : activity.type === 'VIDEO' ? 'Assisti ao vídeo' : 'Li e entendi';
  return (
    <button disabled={busy} onClick={async () => {
      setBusy(true);
      try { onSubmitted(await studentActivities.submit(activity.id, '', [])); } catch (e) { toast.error(errorText(e)); } finally { setBusy(false); }
    }} className="w-full py-3 rounded-2xl text-sm font-semibold bg-[#22C55E] text-white inline-flex items-center justify-center gap-2 disabled:opacity-60">
      {busy ? <Loader2 className="w-4 h-4 animate-spin" /> : <CheckCircle2 className="w-4 h-4" />} {label}
      {activity.maxScore > 0 && ` (+${activity.maxScore} pts)`}
    </button>
  );
}

function ExerciseForm({ activity, submission, onSubmitted }: {
  activity: ActivityDTO; submission: SubmissionDTO | null; onSubmitted: (s: SubmissionDTO) => void;
}) {
  const notebook = activity.type === 'NOTEBOOK_EXERCISE';
  const [text, setText] = useState(submission?.answerText ?? '');
  const [files, setFiles] = useState<File[]>([]);
  const [busy, setBusy] = useState(false);
  const inputRef = useRef<HTMLInputElement>(null);

  const addFiles = (list: FileList | null) => {
    const accepted = Array.from(list ?? []).filter((f) => {
      if (f.size > MAX_FILE_SIZE_MB * 1024 * 1024) { toast.error(`"${f.name}" é maior que ${MAX_FILE_SIZE_MB} MB.`); return false; }
      return true;
    });
    setFiles((current) => [...current, ...accepted]);
    if (inputRef.current) inputRef.current.value = '';
  };

  const send = async () => {
    setBusy(true);
    try {
      onSubmitted(await studentActivities.submit(activity.id, text, files));
      setFiles([]);
    } catch (e) {
      toast.error(errorText(e));
    } finally {
      setBusy(false);
    }
  };

  const ready = notebook ? files.length > 0 || (submission?.attachments.length ?? 0) > 0 : text.trim().length > 0;

  return (
    <section className="bg-white rounded-2xl border border-gray-100 p-5 space-y-3">
      <h2 className="text-sm font-bold text-[#111827]">{submission ? 'Atualizar entrega' : 'Sua entrega'}</h2>
      <textarea className={`${inputClass} ${notebook ? 'min-h-16' : 'min-h-40'}`} value={text} onChange={(e) => setText(e.target.value)}
                placeholder={notebook ? 'Comentário (opcional)' : 'Escreva sua resposta aqui...'} />
      {notebook && (
        <div className="space-y-2">
          <input ref={inputRef} type="file" multiple accept={`image/*,${ACCEPTED_FILE_TYPES}`} capture="environment" className="hidden"
                 onChange={(e) => addFiles(e.target.files)} />
          <button type="button" onClick={() => inputRef.current?.click()}
                  className="w-full py-6 rounded-xl border-2 border-dashed border-gray-300 text-sm text-[#6B7280] hover:border-[#22C55E] hover:text-[#16A34A] flex flex-col items-center gap-1">
            <Camera className="w-6 h-6" /> Tirar foto ou escolher arquivo do caderno
          </button>
          {files.map((f, i) => (
            <div key={`${f.name}-${i}`} className="flex items-center gap-2 text-sm bg-[#F8FAFC] rounded-xl px-3 py-2">
              <span className="flex-1 truncate">{f.name}</span>
              <button onClick={() => setFiles(files.filter((_, j) => j !== i))} className="text-[#9CA3AF] hover:text-[#EF4444]" aria-label="Remover"><X className="w-4 h-4" /></button>
            </div>
          ))}
        </div>
      )}
      <button disabled={busy || !ready} onClick={send}
              className="w-full py-3 rounded-xl text-sm font-semibold bg-[#1E88E5] text-white inline-flex items-center justify-center gap-2 disabled:opacity-50">
        {busy ? <Loader2 className="w-4 h-4 animate-spin" /> : <Send className="w-4 h-4" />} Enviar para correção
      </button>
    </section>
  );
}

function QuizForm({ activity, retake, onSubmitted }: { activity: ActivityDTO; retake: boolean; onSubmitted: (s: SubmissionDTO) => void }) {
  const [answers, setAnswers] = useState<Record<string, string>>({});
  const [busy, setBusy] = useState(false);
  const answered = activity.questions.filter((q) => (answers[q.id] ?? '').trim()).length;

  const send = async () => {
    if (answered < activity.questions.length && !confirm('Algumas questões estão em branco. Enviar mesmo assim?')) return;
    if (activity.type === 'KNOWLEDGE_TEST' && !confirm('O teste permite apenas uma tentativa. Enviar agora?')) return;
    setBusy(true);
    try {
      onSubmitted(await studentActivities.submitQuiz(activity.id,
        activity.questions.map((q) => ({ questionId: q.id, answer: answers[q.id] ?? '' }))));
      setAnswers({});
      window.scrollTo({ top: 0, behavior: 'smooth' });
    } catch (e) {
      toast.error(errorText(e));
    } finally {
      setBusy(false);
    }
  };

  if (activity.questions.length === 0) return <Notice icon={Clock} text="O professor ainda não adicionou questões." />;

  return (
    <section className="bg-white rounded-2xl border border-gray-100 p-5 space-y-4">
      <h2 className="text-sm font-bold text-[#111827]">{retake ? 'Refazer o quiz' : 'Responda'} · {answered}/{activity.questions.length}</h2>
      {activity.questions.map((q, i) => (
        <div key={q.id} className="space-y-2">
          <div className="text-sm font-semibold text-[#111827]">{i + 1}. {q.statement} <span className="text-xs font-normal text-[#B45309]">({q.points} pts)</span></div>
          {q.questionType === 'MULTIPLE_CHOICE' && (
            <div className="grid gap-2">
              {q.options.map((option) => (
                <label key={option} className={`flex items-center gap-2 px-3 py-2 rounded-xl border cursor-pointer text-sm ${answers[q.id] === option ? 'border-[#1E88E5] bg-[#EFF6FF]' : 'border-gray-200 hover:bg-gray-50'}`}>
                  <input type="radio" name={q.id} checked={answers[q.id] === option} onChange={() => setAnswers({ ...answers, [q.id]: option })} />
                  {option}
                </label>
              ))}
            </div>
          )}
          {q.questionType === 'TRUE_FALSE' && (
            <div className="flex gap-2">
              {[['true', 'Verdadeiro'], ['false', 'Falso']].map(([value, label]) => (
                <button key={value} type="button" onClick={() => setAnswers({ ...answers, [q.id]: value })}
                        className={`flex-1 py-2 rounded-xl text-sm border ${answers[q.id] === value ? 'border-[#1E88E5] bg-[#EFF6FF] text-[#1E88E5] font-semibold' : 'border-gray-200'}`}>
                  {label}
                </button>
              ))}
            </div>
          )}
          {q.questionType === 'SHORT_ANSWER' && (
            <input className={inputClass} value={answers[q.id] ?? ''} onChange={(e) => setAnswers({ ...answers, [q.id]: e.target.value })} placeholder="Sua resposta" />
          )}
        </div>
      ))}
      <button disabled={busy} onClick={send}
              className="w-full py-3 rounded-xl text-sm font-semibold bg-[#F59E0B] text-white inline-flex items-center justify-center gap-2 disabled:opacity-50">
        {busy ? <Loader2 className="w-4 h-4 animate-spin" /> : <Send className="w-4 h-4" />} Enviar respostas
      </button>
    </section>
  );
}

function SubmissionResult({ submission }: { submission: SubmissionDTO }) {
  const graded = submission.status === 'GRADED';
  return (
    <section className={`rounded-2xl p-5 space-y-3 border ${graded ? 'bg-[#F0FDF4] border-[#BBF7D0]' : 'bg-[#FFFBEB] border-[#FDE68A]'}`}>
      <div className="flex items-center justify-between gap-2">
        <div className="flex items-center gap-2 font-semibold text-sm" style={{ color: graded ? '#166534' : '#92400E' }}>
          {graded ? <CheckCircle2 className="w-5 h-5" /> : <Clock className="w-5 h-5" />}
          {graded ? 'Corrigida' : 'Enviada — aguardando correção'}
        </div>
        {graded && <div className="text-lg font-bold text-[#166534]">{submission.score}/{submission.maxScore} pts</div>}
      </div>
      {submission.feedback && <p className="text-sm text-[#166534]"><strong>Professor:</strong> {submission.feedback}</p>}
      {submission.answerText && <p className="text-sm text-[#374151] whitespace-pre-wrap bg-white/70 rounded-xl p-3">{submission.answerText}</p>}
      {submission.attachments.length > 0 && <AttachmentList attachments={submission.attachments} />}
      {submission.answers.length > 0 && (
        <ul className="space-y-2">
          {submission.answers.map((a) => (
            <li key={a.questionId} className="bg-white/80 rounded-xl p-3 text-sm">
              <div className="flex items-start gap-2">
                {a.correct ? <CheckCircle2 className="w-4 h-4 text-[#22C55E] mt-0.5" /> : <XCircle className="w-4 h-4 text-[#EF4444] mt-0.5" />}
                <div>
                  <div className="font-semibold text-[#111827]">{a.statement}</div>
                  <div className="text-[#6B7280]">Sua resposta: {formatAnswer(a.answer) || '(em branco)'} · +{a.pointsEarned} pts</div>
                  {!a.correct && a.correctAnswer && <div className="text-[#166534]">Correta: {formatAnswer(a.correctAnswer)}</div>}
                  {a.explanation && <div className="text-[#6B7280] mt-1">{a.explanation}</div>}
                </div>
              </div>
            </li>
          ))}
        </ul>
      )}
    </section>
  );
}

function formatAnswer(value: string | null) {
  if (value === 'true') return 'Verdadeiro';
  if (value === 'false') return 'Falso';
  return value ?? '';
}
