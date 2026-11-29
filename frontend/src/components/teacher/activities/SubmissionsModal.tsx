import { useEffect, useState } from 'react';
import { CheckCircle2, Clock, Loader2, X, XCircle } from 'lucide-react';
import { toast } from 'sonner';
import { teacherActivities, type ActivityDTO, type SubmissionDTO } from '../../../services/activityService';
import { AttachmentList } from '../../shared/Attachments';
import { ListSkeleton } from '../../shared/Skeletons';
import { errorText, inputClass } from '../../shared/activityUi';

export function SubmissionsModal({ activity, onClose }: { activity: ActivityDTO; onClose: () => void }) {
  const [submissions, setSubmissions] = useState<SubmissionDTO[] | null>(null);

  useEffect(() => {
    teacherActivities.submissions(activity.id).then(setSubmissions).catch((e) => { toast.error(errorText(e)); setSubmissions([]); });
  }, [activity.id]);

  const pending = submissions?.filter((s) => s.status === 'SUBMITTED').length ?? 0;

  return (
    <div className="fixed inset-0 bg-black/40 z-50 flex items-stretch sm:items-center justify-center sm:p-4" onClick={onClose}>
      <div className="bg-[#F8FAFC] w-full max-w-2xl sm:rounded-2xl shadow-2xl flex flex-col max-h-screen sm:max-h-[92vh]" onClick={(e) => e.stopPropagation()}>
        <div className="flex items-center justify-between px-5 py-4 bg-white border-b border-gray-100 sm:rounded-t-2xl">
          <div>
            <div className="text-xs font-semibold uppercase tracking-wider text-[#1E88E5]">Entregas</div>
            <h2 className="text-lg font-bold text-[#111827]">{activity.title}</h2>
            {submissions && <div className="text-xs text-[#6B7280]">{submissions.length} entregas · {pending} aguardando correção</div>}
          </div>
          <button onClick={onClose} aria-label="Fechar" className="text-[#6B7280]"><X className="w-5 h-5" /></button>
        </div>
        <div className="flex-1 overflow-y-auto p-5 space-y-3">
          {submissions === null ? <ListSkeleton rows={3} /> : submissions.length === 0 ? (
            <p className="text-center text-sm text-[#6B7280] py-8">Nenhum aluno entregou ainda.</p>
          ) : submissions.map((s) => (
            <SubmissionCard key={s.id} submission={s}
                            onGraded={(g) => setSubmissions((list) => list?.map((x) => (x.id === g.id ? g : x)) ?? null)} />
          ))}
        </div>
      </div>
    </div>
  );
}

function SubmissionCard({ submission, onGraded }: { submission: SubmissionDTO; onGraded: (s: SubmissionDTO) => void }) {
  const [score, setScore] = useState(submission.score ?? submission.maxScore);
  const [feedback, setFeedback] = useState(submission.feedback ?? '');
  const [busy, setBusy] = useState(false);
  const manual = submission.activityType === 'WRITING_EXERCISE' || submission.activityType === 'NOTEBOOK_EXERCISE';

  const grade = async () => {
    setBusy(true);
    try {
      onGraded(await teacherActivities.grade(submission.id, score, feedback));
      toast.success('Nota salva.');
    } catch (error) {
      toast.error(errorText(error));
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="bg-white rounded-2xl border border-gray-100 p-4 space-y-3">
      <div className="flex items-center justify-between gap-2">
        <div>
          <div className="font-semibold text-sm text-[#111827]">{submission.studentName || submission.studentUsername}</div>
          <div className="text-xs text-[#6B7280]">{new Date(submission.submittedAt).toLocaleString('pt-BR')}</div>
        </div>
        {submission.status === 'GRADED' ? (
          <span className="inline-flex items-center gap-1 text-xs font-semibold px-2 py-1 rounded-lg bg-[#F0FDF4] text-[#16A34A]">
            <CheckCircle2 className="w-3.5 h-3.5" /> {submission.score}/{submission.maxScore}
          </span>
        ) : (
          <span className="inline-flex items-center gap-1 text-xs font-semibold px-2 py-1 rounded-lg bg-[#FFFBEB] text-[#B45309]">
            <Clock className="w-3.5 h-3.5" /> Aguardando correção
          </span>
        )}
      </div>

      {submission.answerText && <p className="text-sm text-[#374151] whitespace-pre-wrap bg-[#F8FAFC] rounded-xl p-3">{submission.answerText}</p>}
      <AttachmentList attachments={submission.attachments} />

      {submission.answers.length > 0 && (
        <ul className="space-y-1">
          {submission.answers.map((a) => (
            <li key={a.questionId} className="text-xs flex items-start gap-1.5">
              {a.correct ? <CheckCircle2 className="w-3.5 h-3.5 text-[#22C55E] mt-0.5" /> : <XCircle className="w-3.5 h-3.5 text-[#EF4444] mt-0.5" />}
              <span><strong>{a.statement}</strong> — {a.answer || '(em branco)'}{!a.correct && a.correctAnswer && <> · correta: {a.correctAnswer}</>}</span>
            </li>
          ))}
        </ul>
      )}

      {manual && (
        <div className="grid grid-cols-[100px_1fr_auto] gap-2 items-center pt-1">
          <input type="number" min={0} max={submission.maxScore} className={inputClass} value={score}
                 onChange={(e) => setScore(Number(e.target.value))} title={`Nota (máx. ${submission.maxScore})`} />
          <input className={inputClass} value={feedback} onChange={(e) => setFeedback(e.target.value)} placeholder="Comentário para o aluno" />
          <button disabled={busy} onClick={grade} className="px-3 py-2 rounded-xl text-sm font-semibold bg-[#22C55E] text-white inline-flex items-center gap-1.5">
            {busy && <Loader2 className="w-4 h-4 animate-spin" />} {submission.status === 'GRADED' ? 'Atualizar' : 'Corrigir'}
          </button>
        </div>
      )}
    </div>
  );
}
