import { useState } from 'react';
import { Loader2, Plus, Save, Trash2, X } from 'lucide-react';
import { toast } from 'sonner';
import {
  QUESTION_TYPE_LABELS, TYPE_LABELS, teacherActivities,
  type ActivityDTO, type ActivityQuestionDTO, type ActivityRequest, type ActivityType, type QuestionType,
} from '../../../services/activityService';
import type { AttachmentDTO } from '../../../services/fileService';
import { AttachmentList, AttachmentsHeader, FileUploadButton } from '../../shared/Attachments';
import { TypeBadge, errorText, inputClass } from '../../shared/activityUi';

interface Props {
  topicId: string;
  type: ActivityType;
  activity?: ActivityDTO;
  onClose: () => void;
  onSaved: () => void;
}

const CONTENT_LABEL: Partial<Record<ActivityType, string>> = {
  EXPLANATION: 'Explicação do tema',
  WRITING_EXERCISE: 'Enunciado do exercício',
  NOTEBOOK_EXERCISE: 'Exercício para fazer no caderno',
  VIDEO: 'Resumo do vídeo (opcional)',
  WORDWALL_GAME: 'Orientações do jogo (opcional)',
  QUIZ: 'Texto de apoio (opcional)',
  KNOWLEDGE_TEST: 'Texto de apoio (opcional)',
};

export function ActivityEditorModal({ topicId, type, activity: initial, onClose, onSaved }: Props) {
  const [activity, setActivity] = useState<ActivityDTO | undefined>(initial);
  const [title, setTitle] = useState(initial?.title ?? '');
  const [instructions, setInstructions] = useState(initial?.instructions ?? '');
  const [content, setContent] = useState(initial?.content ?? '');
  const [externalUrl, setExternalUrl] = useState(initial?.externalUrl ?? '');
  const [points, setPoints] = useState(initial?.points ?? (type === 'EXPLANATION' || type === 'VIDEO' ? 5 : 10));
  const [availableAt, setAvailableAt] = useState(initial?.availableAt ?? '');
  const [dueDate, setDueDate] = useState(initial?.dueDate ?? '');
  const [weeklyReview, setWeeklyReview] = useState(initial?.weeklyReview ?? false);
  const [published, setPublished] = useState(initial ? initial.status === 'PUBLISHED' : false);
  const [attachments, setAttachments] = useState<AttachmentDTO[]>(initial?.attachments ?? []);
  const [questions, setQuestions] = useState<ActivityQuestionDTO[]>(initial?.questions ?? []);
  const [saving, setSaving] = useState(false);

  const hasQuestions = type === 'QUIZ' || type === 'KNOWLEDGE_TEST';
  const needsUrl = type === 'VIDEO' || type === 'WORDWALL_GAME';

  const save = async () => {
    setSaving(true);
    const body: ActivityRequest = {
      type, title, instructions, content, externalUrl,
      points: hasQuestions ? 0 : points,
      availableAt: availableAt || null,
      dueDate: dueDate || null,
      weeklyReview,
      status: published ? 'PUBLISHED' : 'DRAFT',
    };
    try {
      const saved = activity
        ? await teacherActivities.updateActivity(activity.id, body)
        : await teacherActivities.createActivity(topicId, body);
      setActivity(saved);
      toast.success(activity ? 'Atividade salva.' : 'Atividade criada! Agora você pode anexar arquivos' + (hasQuestions ? ' e adicionar questões.' : '.'));
      onSaved();
    } catch (error) {
      toast.error(errorText(error));
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="fixed inset-0 bg-black/40 z-50 flex items-stretch sm:items-center justify-center sm:p-4" onClick={onClose}>
      <div className="bg-[#F8FAFC] w-full max-w-2xl sm:rounded-2xl shadow-2xl flex flex-col max-h-screen sm:max-h-[92vh]" onClick={(e) => e.stopPropagation()}>
        <div className="flex items-center justify-between px-5 py-4 bg-white border-b border-gray-100 sm:rounded-t-2xl">
          <div className="space-y-1">
            <TypeBadge type={type} label={TYPE_LABELS[type]} />
            <h2 className="text-lg font-bold text-[#111827]">{activity ? 'Editar atividade' : 'Nova atividade'}</h2>
          </div>
          <button onClick={onClose} aria-label="Fechar" className="text-[#6B7280]"><X className="w-5 h-5" /></button>
        </div>

        <div className="flex-1 overflow-y-auto p-5 space-y-4">
          <section className="bg-white rounded-2xl border border-gray-100 p-4 space-y-3">
            <label className="block text-xs font-semibold text-[#6B7280]">Título
              <input className={`${inputClass} mt-1`} value={title} onChange={(e) => setTitle(e.target.value)}
                     placeholder={type === 'WORDWALL_GAME' ? 'Ex.: Wild animals - wordsearch (kids)' : 'Ex.: Present Perfect Exercise'} />
            </label>
            <label className="block text-xs font-semibold text-[#6B7280]">Instruções para o aluno
              <textarea className={`${inputClass} mt-1 min-h-16`} value={instructions} onChange={(e) => setInstructions(e.target.value)} />
            </label>
            <label className="block text-xs font-semibold text-[#6B7280]">{CONTENT_LABEL[type]}
              <textarea className={`${inputClass} mt-1 ${type === 'EXPLANATION' ? 'min-h-40' : 'min-h-24'}`} value={content} onChange={(e) => setContent(e.target.value)} />
            </label>
            {needsUrl && (
              <label className="block text-xs font-semibold text-[#6B7280]">
                {type === 'VIDEO' ? 'Link do vídeo (YouTube/Vimeo) — ou anexe o arquivo abaixo' : 'Link de acesso do Wordwall'}
                <input className={`${inputClass} mt-1`} value={externalUrl} onChange={(e) => setExternalUrl(e.target.value)}
                       placeholder={type === 'VIDEO' ? 'https://youtu.be/...' : 'https://wordwall.net/...'} />
              </label>
            )}
            {activity?.embedUrl && (
              <div className="aspect-video rounded-xl overflow-hidden bg-black">
                <iframe src={activity.embedUrl} title="Prévia" className="w-full h-full" allowFullScreen loading="lazy" />
              </div>
            )}
          </section>

          <section className="bg-white rounded-2xl border border-gray-100 p-4 grid grid-cols-2 gap-3">
            {!hasQuestions ? (
              <label className="block text-xs font-semibold text-[#6B7280]">Pontos
                <input type="number" min={0} className={`${inputClass} mt-1`} value={points} onChange={(e) => setPoints(Number(e.target.value))} />
              </label>
            ) : (
              <div className="text-xs font-semibold text-[#6B7280]">Pontos
                <div className="mt-1 px-3 py-2 rounded-xl bg-gray-50 text-sm text-[#111827]">{questions.reduce((s, q) => s + q.points, 0)} (soma das questões)</div>
              </div>
            )}
            <label className="flex items-end gap-2 text-sm text-[#374151] pb-2">
              <input type="checkbox" checked={published} onChange={(e) => setPublished(e.target.checked)} className="w-4 h-4" />
              Publicada (visível aos alunos)
            </label>
            <label className="block text-xs font-semibold text-[#6B7280]">Início
              <input type="date" className={`${inputClass} mt-1`} value={availableAt} onChange={(e) => setAvailableAt(e.target.value)} />
            </label>
            <label className="block text-xs font-semibold text-[#6B7280]">Prazo final
              <input type="date" className={`${inputClass} mt-1`} value={dueDate} onChange={(e) => setDueDate(e.target.value)} />
            </label>
            <label className="col-span-2 flex items-center gap-2 text-sm text-[#374151]">
              <input type="checkbox" checked={weeklyReview} onChange={(e) => setWeeklyReview(e.target.checked)} className="w-4 h-4" />
              Revisão semanal (atividade prática valendo pontos — exige início e prazo)
            </label>
          </section>

          {activity ? (
            <>
              <section className="bg-white rounded-2xl border border-gray-100 p-4 space-y-2">
                <div className="flex items-center justify-between">
                  <AttachmentsHeader count={attachments.length} />
                  <FileUploadButton uploadPath={teacherActivities.uploadPath(activity.id)}
                                    onUploaded={(a) => { setAttachments((l) => [...l, a]); onSaved(); }} />
                </div>
                <AttachmentList attachments={attachments} canDelete
                                onDeleted={(id) => { setAttachments((l) => l.filter((a) => a.id !== id)); onSaved(); }} />
                {attachments.length === 0 && <p className="text-xs text-[#9CA3AF]">PDF, imagens, áudio, vídeo e Office (até 10 MB).</p>}
              </section>
              {hasQuestions && (
                <QuestionsEditor activityId={activity.id} questions={questions}
                                 onChange={(list) => { setQuestions(list); onSaved(); }} />
              )}
            </>
          ) : (
            <p className="text-xs text-[#6B7280] text-center">Salve a atividade para anexar arquivos{hasQuestions ? ' e adicionar questões' : ''}.</p>
          )}
        </div>

        <div className="px-5 py-4 bg-white border-t border-gray-100 flex justify-end gap-2 sm:rounded-b-2xl">
          <button onClick={onClose} className="px-4 py-2 rounded-xl text-sm border border-gray-200 text-[#6B7280]">Fechar</button>
          <button disabled={saving || !title.trim()} onClick={save}
                  className="px-4 py-2 rounded-xl text-sm font-semibold bg-[#1E88E5] text-white disabled:opacity-50 inline-flex items-center gap-2">
            {saving ? <Loader2 className="w-4 h-4 animate-spin" /> : <Save className="w-4 h-4" />} Salvar
          </button>
        </div>
      </div>
    </div>
  );
}

function QuestionsEditor({ activityId, questions, onChange }: {
  activityId: string; questions: ActivityQuestionDTO[]; onChange: (q: ActivityQuestionDTO[]) => void;
}) {
  const [adding, setAdding] = useState(questions.length === 0);
  return (
    <section className="bg-white rounded-2xl border border-gray-100 p-4 space-y-3">
      <div className="flex items-center justify-between">
        <h3 className="text-sm font-bold text-[#111827]">Questões ({questions.length})</h3>
        {!adding && (
          <button onClick={() => setAdding(true)} className="inline-flex items-center gap-1 px-3 py-1.5 rounded-lg text-xs font-semibold border border-gray-200 text-[#1E88E5]">
            <Plus className="w-3.5 h-3.5" /> Nova questão
          </button>
        )}
      </div>
      {questions.map((q, i) => (
        <QuestionForm key={q.id} index={i + 1} activityId={activityId} question={q}
                      onSaved={(saved) => onChange(questions.map((x) => (x.id === saved.id ? saved : x)))}
                      onDeleted={() => onChange(questions.filter((x) => x.id !== q.id))} />
      ))}
      {adding && (
        <QuestionForm index={questions.length + 1} activityId={activityId}
                      onSaved={(saved) => { onChange([...questions, saved]); setAdding(false); }}
                      onCancel={() => setAdding(false)} />
      )}
    </section>
  );
}

function QuestionForm({ index, activityId, question, onSaved, onDeleted, onCancel }: {
  index: number; activityId: string; question?: ActivityQuestionDTO;
  onSaved: (q: ActivityQuestionDTO) => void; onDeleted?: () => void; onCancel?: () => void;
}) {
  const [statement, setStatement] = useState(question?.statement ?? '');
  const [questionType, setQuestionType] = useState<QuestionType>(question?.questionType ?? 'MULTIPLE_CHOICE');
  const [options, setOptions] = useState<string[]>(question?.options.length ? question.options : ['', '', '']);
  const [correctAnswer, setCorrectAnswer] = useState(question?.correctAnswer ?? '');
  const [explanation, setExplanation] = useState(question?.explanation ?? '');
  const [points, setPoints] = useState(question?.points ?? 1);
  const [busy, setBusy] = useState(false);
  const [open, setOpen] = useState(!question);

  const save = async () => {
    setBusy(true);
    try {
      const body = { statement, questionType, options: questionType === 'MULTIPLE_CHOICE' ? options : [], correctAnswer, explanation, points };
      const saved = question
        ? await teacherActivities.updateQuestion(question.id, body)
        : await teacherActivities.addQuestion(activityId, body);
      toast.success('Questão salva.');
      onSaved(saved);
      if (question) setOpen(false);
    } catch (error) {
      toast.error(errorText(error));
    } finally {
      setBusy(false);
    }
  };

  const remove = async () => {
    if (!question || !confirm('Remover esta questão?')) return;
    setBusy(true);
    try {
      await teacherActivities.deleteQuestion(question.id);
      onDeleted?.();
    } catch (error) {
      toast.error(errorText(error));
      setBusy(false);
    }
  };

  if (question && !open) {
    return (
      <button onClick={() => setOpen(true)} className="w-full text-left rounded-xl border border-gray-100 bg-[#F8FAFC] p-3 hover:border-[#1E88E5]/40">
        <div className="text-sm font-semibold text-[#111827]">{index}. {question.statement}</div>
        <div className="text-xs text-[#6B7280] mt-0.5">
          {QUESTION_TYPE_LABELS[question.questionType]} · Resposta: <strong>{question.questionType === 'TRUE_FALSE' ? (question.correctAnswer === 'true' ? 'Verdadeiro' : 'Falso') : question.correctAnswer}</strong> · {question.points} pts
        </div>
      </button>
    );
  }

  return (
    <div className="rounded-xl border border-[#FDE68A] bg-[#FFFBEB] p-3 space-y-2">
      <div className="grid grid-cols-[1fr_auto] gap-2">
        <input className={inputClass} value={statement} onChange={(e) => setStatement(e.target.value)} placeholder={`Questão ${index}`} />
        <select className={inputClass} value={questionType} onChange={(e) => { setQuestionType(e.target.value as QuestionType); setCorrectAnswer(''); }}>
          {(Object.keys(QUESTION_TYPE_LABELS) as QuestionType[]).map((t) => <option key={t} value={t}>{QUESTION_TYPE_LABELS[t]}</option>)}
        </select>
      </div>

      {questionType === 'MULTIPLE_CHOICE' && (
        <div className="space-y-1.5">
          {options.map((option, i) => (
            <div key={i} className="flex items-center gap-2">
              <input type="radio" name={`correct-${question?.id ?? 'new'}`} checked={option !== '' && option === correctAnswer}
                     onChange={() => setCorrectAnswer(option)} title="Marcar como correta" className="w-4 h-4" />
              <input className={inputClass} value={option} placeholder={`Alternativa ${i + 1}`}
                     onChange={(e) => {
                       const next = [...options];
                       if (correctAnswer === options[i]) setCorrectAnswer(e.target.value);
                       next[i] = e.target.value;
                       setOptions(next);
                     }} />
              {options.length > 2 && (
                <button onClick={() => setOptions(options.filter((_, j) => j !== i))} className="text-[#9CA3AF] hover:text-[#EF4444]" aria-label="Remover alternativa"><X className="w-4 h-4" /></button>
              )}
            </div>
          ))}
          <button onClick={() => setOptions([...options, ''])} className="text-xs text-[#1E88E5] font-semibold">+ alternativa</button>
          <p className="text-xs text-[#92400E]">Marque o círculo da alternativa correta.</p>
        </div>
      )}
      {questionType === 'TRUE_FALSE' && (
        <div className="flex gap-2">
          {[['true', 'Verdadeiro'], ['false', 'Falso']].map(([value, label]) => (
            <button key={value} onClick={() => setCorrectAnswer(value)}
                    className={`flex-1 py-2 rounded-xl text-sm border ${correctAnswer === value ? 'bg-[#F59E0B] text-white border-[#F59E0B]' : 'bg-white border-gray-200'}`}>
              {label}
            </button>
          ))}
        </div>
      )}
      {questionType === 'SHORT_ANSWER' && (
        <input className={inputClass} value={correctAnswer} onChange={(e) => setCorrectAnswer(e.target.value)} placeholder="Resposta esperada (maiúsculas e acentos são ignorados)" />
      )}

      <div className="grid grid-cols-[1fr_90px] gap-2">
        <input className={inputClass} value={explanation} onChange={(e) => setExplanation(e.target.value)} placeholder="Explicação (mostrada após responder)" />
        <input type="number" min={0} className={inputClass} value={points} onChange={(e) => setPoints(Number(e.target.value))} title="Pontos" />
      </div>
      <div className="flex justify-end gap-2">
        {question && <button disabled={busy} onClick={remove} className="mr-auto p-2 rounded-lg text-[#EF4444]" aria-label="Remover questão"><Trash2 className="w-4 h-4" /></button>}
        {(onCancel || question) && <button onClick={() => (question ? setOpen(false) : onCancel?.())} className="px-3 py-1.5 rounded-lg text-xs border border-gray-200 bg-white">Cancelar</button>}
        <button disabled={busy || !statement.trim() || !correctAnswer.trim()} onClick={save}
                className="px-3 py-1.5 rounded-lg text-xs font-semibold bg-[#F59E0B] text-white disabled:opacity-50">
          {busy ? 'Salvando...' : 'Salvar questão'}
        </button>
      </div>
    </div>
  );
}
