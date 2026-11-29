import { useState } from 'react';
import { CheckCircle2, Circle, FileText, HelpCircle, Loader2, XCircle } from 'lucide-react';
import { toast } from 'sonner';
import {
  answerContentQuestion, setContentCompleted,
  type AssignmentProgressDTO, type ContentDTO, type ContentProgressDTO,
} from '../../services/StudentAssignmentService';
import { AttachmentList, AttachmentsHeader } from '../shared/Attachments';

interface ContentCardProps {
  assignmentId: string;
  content: ContentDTO;
  progress?: ContentProgressDTO;
  onProgress: (progress: AssignmentProgressDTO) => void;
}

interface Feedback {
  correct: boolean;
  correctAnswer: string;
  explanation: string | null;
  pointsEarned: number;
}

export function ContentCard({ assignmentId, content, progress, onProgress }: ContentCardProps) {
  const [busy, setBusy] = useState(false);
  const [answer, setAnswer] = useState(progress?.answer ?? '');
  const [feedback, setFeedback] = useState<Feedback | null>(null);
  const completed = Boolean(progress?.completed);
  const question = content.question;

  const toggleCompleted = async () => {
    setBusy(true);
    try {
      onProgress(await setContentCompleted(assignmentId, content.id, !completed));
    } catch (error) {
      toast.error(error instanceof Error ? error.message : 'Erro ao atualizar progresso.');
    } finally {
      setBusy(false);
    }
  };

  const submitAnswer = async () => {
    if (!answer.trim()) return;
    setBusy(true);
    try {
      const result = await answerContentQuestion(assignmentId, content.id, answer);
      setFeedback(result);
      onProgress(result.progress);
      if (result.correct) toast.success(`Resposta correta! +${result.pointsEarned} pts`);
    } catch (error) {
      toast.error(error instanceof Error ? error.message : 'Erro ao enviar resposta.');
    } finally {
      setBusy(false);
    }
  };

  const previousCorrect = feedback ? feedback.correct : progress?.correct;

  return (
    <div className={`rounded-3xl p-4 border transition-colors ${completed ? 'bg-[#F0FDF4] border-[#BBF7D0]' : 'bg-[#F8FAFC] border-gray-100'}`}>
      <div className="flex items-start justify-between gap-3 mb-3">
        <div>
          <h3 className="text-base font-semibold text-[#111827]">{content.title}</h3>
          <p className="text-xs text-[#6B7280]">Leitura {content.orderIndex}</p>
        </div>
        <span className="inline-flex items-center gap-1 text-xs font-semibold text-[#1E88E5]">
          <FileText className="w-4 h-4" /> Conteúdo
        </span>
      </div>
      <div className="text-sm text-[#374151] leading-relaxed whitespace-pre-wrap">{content.content}</div>

      {(content.attachments?.length ?? 0) > 0 && (
        <div className="mt-4 space-y-1.5">
          <AttachmentsHeader count={content.attachments!.length} />
          <AttachmentList attachments={content.attachments!} />
        </div>
      )}

      {question && (
        <div className="mt-4 rounded-2xl bg-white border border-[#FDE68A] p-4 space-y-3">
          <div className="flex items-start gap-2">
            <HelpCircle className="w-4 h-4 text-[#F59E0B] mt-0.5 flex-shrink-0" />
            <div className="text-sm font-semibold text-[#111827]">{question.statement}</div>
            <span className="ml-auto text-xs font-semibold text-[#B45309] whitespace-nowrap">{question.points} pts</span>
          </div>
          <div className="flex gap-2">
            <input
              value={answer}
              onChange={(e) => setAnswer(e.target.value)}
              onKeyDown={(e) => { if (e.key === 'Enter') void submitAnswer(); }}
              placeholder="Sua resposta"
              className="flex-1 px-3 py-2 text-sm border border-gray-200 rounded-xl focus:outline-none focus:border-[#F59E0B]"
            />
            <button
              disabled={busy || !answer.trim()}
              onClick={submitAnswer}
              className="px-4 py-2 rounded-xl text-sm font-semibold bg-[#F59E0B] text-white disabled:opacity-50"
            >
              {busy ? <Loader2 className="w-4 h-4 animate-spin" /> : 'Responder'}
            </button>
          </div>
          {previousCorrect !== null && previousCorrect !== undefined && (
            <div className={`text-sm rounded-xl px-3 py-2 flex items-start gap-2 ${previousCorrect ? 'bg-[#F0FDF4] text-[#166534]' : 'bg-[#FEF2F2] text-[#991B1B]'}`}>
              {previousCorrect ? <CheckCircle2 className="w-4 h-4 mt-0.5" /> : <XCircle className="w-4 h-4 mt-0.5" />}
              <div>
                <div className="font-semibold">{previousCorrect ? 'Correto!' : 'Ainda não.'}</div>
                {feedback && !feedback.correct && <div>Resposta esperada: <strong>{feedback.correctAnswer}</strong></div>}
                {feedback?.explanation && <div className="mt-1">{feedback.explanation}</div>}
              </div>
            </div>
          )}
        </div>
      )}

      <div className="mt-4 flex justify-end">
        <button
          disabled={busy}
          onClick={toggleCompleted}
          className={`inline-flex items-center gap-2 px-4 py-2 rounded-xl text-sm font-semibold transition-colors ${completed ? 'bg-[#22C55E] text-white' : 'bg-white border border-gray-200 text-[#374151] hover:border-[#22C55E]'}`}
        >
          {completed ? <CheckCircle2 className="w-4 h-4" /> : <Circle className="w-4 h-4" />}
          {completed ? 'Concluído' : 'Marcar como concluído'}
        </button>
      </div>
    </div>
  );
}
