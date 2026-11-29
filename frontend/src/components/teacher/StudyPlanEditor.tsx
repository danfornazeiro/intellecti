import { useCallback, useEffect, useRef, useState } from 'react';
import { motion } from 'motion/react';
import {
  X, Save, Trash2, Plus, Loader2, HelpCircle, ChevronDown, ChevronUp, CheckCircle, FileText,
} from 'lucide-react';
import { toast } from 'sonner';
import {
  addContentToDay, addDayToStudyPlan, deleteContent, deleteDay, deleteQuestion, fetchStudyPlanById,
  saveQuestion, updateContent, updateDay, updateStudyPlan, type StudyPlanResponse,
} from '../../services/lessonService';
import type { AttachmentDTO } from '../../services/fileService';
import { AttachmentList, AttachmentsHeader, FileUploadButton } from '../shared/Attachments';

type Plan = StudyPlanResponse;
type Day = NonNullable<Plan['days']>[number];
type Content = NonNullable<Day['contents']>[number];

interface StudyPlanEditorProps {
  planId: string;
  readOnly?: boolean;
  onClose: () => void;
  onChanged: () => void;
}

const inputClass =
  'w-full px-3 py-2 text-sm border border-gray-200 rounded-xl focus:outline-none focus:border-[#1E88E5] focus:ring-2 focus:ring-[#1E88E5]/10';

function errorMessage(error: unknown, fallback: string) {
  return error instanceof Error ? error.message : fallback;
}

export function StudyPlanEditor({ planId, readOnly = false, onClose, onChanged }: StudyPlanEditorProps) {
  const [plan, setPlan] = useState<Plan | null>(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [status, setStatus] = useState('DRAFT');
  const [expandedDay, setExpandedDay] = useState<string | null>(null);
  const onCloseRef = useRef(onClose);
  onCloseRef.current = onClose;

  const load = useCallback(async () => {
    try {
      const data = await fetchStudyPlanById(planId);
      setPlan(data);
      setTitle(data.title ?? '');
      setDescription(data.description ?? '');
      setStatus(data.studyPlanStatus ?? 'DRAFT');
      setExpandedDay((current) => current ?? data.days?.[0]?.id ?? null);
    } catch (error) {
      toast.error(errorMessage(error, 'Erro ao carregar o plano.'));
      onCloseRef.current();
    } finally {
      setLoading(false);
    }
  }, [planId]);

  useEffect(() => {
    void load();
  }, [load]);

  const run = async (action: () => Promise<unknown>, success: string) => {
    setSaving(true);
    try {
      await action();
      toast.success(success);
      await load();
      onChanged();
    } catch (error) {
      toast.error(errorMessage(error, 'Não foi possível salvar.'));
    } finally {
      setSaving(false);
    }
  };

  const savePlan = (nextStatus = status) =>
    run(() => updateStudyPlan(planId, { title, description, studyPlanStatus: nextStatus }),
      nextStatus === 'PUBLISHED' && status !== 'PUBLISHED' ? 'Plano publicado!' : 'Plano salvo!');

  const addDay = () => {
    const nextNumber = (plan?.days?.reduce((max, d) => Math.max(max, d.number ?? 0), 0) ?? 0) + 1;
    return run(() => addDayToStudyPlan(planId, { number: nextNumber, title: `Dia ${nextNumber}`, description: '' }),
      'Dia adicionado.');
  };

  return (
    <div className="fixed inset-0 bg-black/40 z-50 flex items-stretch sm:items-center justify-center p-0 sm:p-4" onClick={onClose}>
      <motion.div
        initial={{ opacity: 0, y: 16 }}
        animate={{ opacity: 1, y: 0 }}
        onClick={(e) => e.stopPropagation()}
        className="bg-[#F8FAFC] w-full max-w-3xl sm:rounded-2xl shadow-2xl flex flex-col max-h-screen sm:max-h-[90vh]"
      >
        <div className="flex items-center justify-between px-5 py-4 bg-white border-b border-gray-100 sm:rounded-t-2xl">
          <div>
            <div className="text-xs font-semibold uppercase tracking-wider text-[#1E88E5]">
              {readOnly ? 'Visualizar plano' : 'Editar plano'}
            </div>
            <h2 className="text-lg font-bold text-[#111827] truncate">{plan?.title ?? 'Carregando...'}</h2>
          </div>
          <button onClick={onClose} className="text-[#6B7280] hover:text-[#111827]" aria-label="Fechar">
            <X className="w-5 h-5" />
          </button>
        </div>

        {loading || !plan ? (
          <div className="flex-1 flex items-center justify-center p-12 text-[#6B7280]">
            <Loader2 className="w-6 h-6 animate-spin text-[#1E88E5]" />
          </div>
        ) : (
          <div className="flex-1 overflow-y-auto p-5 space-y-4">
            <section className="bg-white rounded-2xl p-5 border border-gray-100 space-y-3">
              <label className="block text-xs font-semibold text-[#6B7280]">Título</label>
              <input className={inputClass} value={title} disabled={readOnly} onChange={(e) => setTitle(e.target.value)} />
              <label className="block text-xs font-semibold text-[#6B7280]">Descrição</label>
              <textarea className={`${inputClass} min-h-20`} value={description} disabled={readOnly}
                        onChange={(e) => setDescription(e.target.value)} />
              <div className="flex flex-wrap items-center gap-2 pt-1">
                <span className={`px-2.5 py-1 rounded-lg text-xs font-semibold ${status === 'PUBLISHED' ? 'bg-[#F0FDF4] text-[#16A34A]' : 'bg-gray-100 text-[#6B7280]'}`}>
                  {status === 'PUBLISHED' ? 'Publicado' : 'Rascunho'}
                </span>
                {!readOnly && (
                  <div className="ml-auto flex flex-wrap gap-2">
                    {status === 'PUBLISHED' ? (
                      <button disabled={saving} onClick={() => savePlan('DRAFT')}
                              className="px-3 py-2 rounded-xl text-xs border border-gray-200 text-[#6B7280] hover:bg-gray-50">
                        Voltar para rascunho
                      </button>
                    ) : (
                      <button disabled={saving} onClick={() => savePlan('PUBLISHED')}
                              className="px-3 py-2 rounded-xl text-xs bg-[#22C55E] text-white font-semibold hover:bg-[#16A34A] flex items-center gap-1.5">
                        <CheckCircle className="w-3.5 h-3.5" /> Publicar
                      </button>
                    )}
                    <button disabled={saving || !title.trim()} onClick={() => savePlan()}
                            className="px-3 py-2 rounded-xl text-xs bg-[#1E88E5] text-white font-semibold hover:bg-blue-600 flex items-center gap-1.5 disabled:opacity-50">
                      {saving ? <Loader2 className="w-3.5 h-3.5 animate-spin" /> : <Save className="w-3.5 h-3.5" />} Salvar
                    </button>
                  </div>
                )}
              </div>
            </section>

            {(plan.days ?? []).map((day) => (
              <DayEditor
                key={day.id}
                day={day}
                readOnly={readOnly}
                saving={saving}
                expanded={expandedDay === day.id}
                onToggle={() => setExpandedDay(expandedDay === day.id ? null : day.id)}
                run={run}
              />
            ))}

            {(plan.days ?? []).length === 0 && (
              <div className="text-center text-sm text-[#6B7280] bg-white border border-dashed border-gray-200 rounded-2xl p-6">
                Este plano ainda não tem dias.
              </div>
            )}

            {!readOnly && (
              <button disabled={saving} onClick={addDay}
                      className="w-full py-3 rounded-2xl border-2 border-dashed border-gray-200 text-sm text-[#1E88E5] font-semibold hover:border-[#1E88E5] hover:bg-[#EFF6FF] flex items-center justify-center gap-2">
                <Plus className="w-4 h-4" /> Adicionar dia
              </button>
            )}
          </div>
        )}
      </motion.div>
    </div>
  );
}

interface DayEditorProps {
  day: Day;
  readOnly: boolean;
  saving: boolean;
  expanded: boolean;
  onToggle: () => void;
  run: (action: () => Promise<unknown>, success: string) => Promise<void>;
}

function DayEditor({ day, readOnly, saving, expanded, onToggle, run }: DayEditorProps) {
  const [number, setNumber] = useState(day.number ?? 1);
  const [title, setTitle] = useState(day.title ?? '');
  const [description, setDescription] = useState(day.description ?? '');
  const contents = day.contents ?? [];

  const addContent = () => {
    const nextOrder = contents.reduce((max, c) => Math.max(max, c.orderIndex ?? 0), 0) + 1;
    return run(() => addContentToDay(day.id, { title: `Conteúdo ${nextOrder}`, content: 'Escreva o conteúdo aqui.', orderIndex: nextOrder }),
      'Conteúdo adicionado.');
  };

  return (
    <section className="bg-white rounded-2xl border border-gray-100 overflow-hidden">
      <button onClick={onToggle} className="w-full flex items-center justify-between px-5 py-4 text-left hover:bg-gray-50">
        <div>
          <div className="text-sm font-semibold text-[#111827]">Dia {day.number} · {day.title}</div>
          <div className="text-xs text-[#6B7280]">{contents.length} {contents.length === 1 ? 'conteúdo' : 'conteúdos'}</div>
        </div>
        {expanded ? <ChevronUp className="w-4 h-4 text-[#6B7280]" /> : <ChevronDown className="w-4 h-4 text-[#6B7280]" />}
      </button>

      {expanded && (
        <div className="px-5 pb-5 space-y-3 border-t border-gray-100 pt-4">
          {!readOnly && (
            <div className="grid grid-cols-[80px_1fr] gap-2">
              <input type="number" min={1} className={inputClass} value={number} onChange={(e) => setNumber(Number(e.target.value))} />
              <input className={inputClass} value={title} onChange={(e) => setTitle(e.target.value)} placeholder="Título do dia" />
              <textarea className={`${inputClass} col-span-2 min-h-16`} value={description}
                        onChange={(e) => setDescription(e.target.value)} placeholder="Descrição do dia" />
              <div className="col-span-2 flex justify-end gap-2">
                <button disabled={saving} onClick={() => { if (confirm('Remover este dia e todos os conteúdos?')) void run(() => deleteDay(day.id), 'Dia removido.'); }}
                        className="px-3 py-2 rounded-xl text-xs border border-gray-200 text-[#EF4444] hover:bg-[#FEF2F2] flex items-center gap-1.5">
                  <Trash2 className="w-3.5 h-3.5" /> Remover dia
                </button>
                <button disabled={saving || !title.trim()} onClick={() => run(() => updateDay(day.id, { number, title, description }), 'Dia salvo.')}
                        className="px-3 py-2 rounded-xl text-xs bg-[#1E88E5] text-white font-semibold flex items-center gap-1.5 disabled:opacity-50">
                  <Save className="w-3.5 h-3.5" /> Salvar dia
                </button>
              </div>
            </div>
          )}
          {readOnly && day.description && <p className="text-sm text-[#6B7280]">{day.description}</p>}

          {contents.map((content) => (
            <ContentEditor key={content.id} content={content} readOnly={readOnly} saving={saving} run={run} />
          ))}

          {!readOnly && (
            <button disabled={saving} onClick={addContent}
                    className="w-full py-2.5 rounded-xl border border-dashed border-gray-300 text-xs text-[#1E88E5] font-semibold hover:bg-[#EFF6FF] flex items-center justify-center gap-1.5">
              <Plus className="w-3.5 h-3.5" /> Adicionar conteúdo
            </button>
          )}
        </div>
      )}
    </section>
  );
}

interface ContentEditorProps {
  content: Content;
  readOnly: boolean;
  saving: boolean;
  run: (action: () => Promise<unknown>, success: string) => Promise<void>;
}

function ContentEditor({ content, readOnly, saving, run }: ContentEditorProps) {
  const [title, setTitle] = useState(content.title ?? '');
  const [text, setText] = useState(content.content ?? '');
  const [order, setOrder] = useState(content.orderIndex ?? 1);
  const question = content.question ?? null;
  const [showQuestion, setShowQuestion] = useState(Boolean(question));
  const [statement, setStatement] = useState(question?.statement ?? '');
  const [answer, setAnswer] = useState(question?.correctAnswer ?? '');
  const [explanation, setExplanation] = useState(question?.explanation ?? '');
  const [points, setPoints] = useState(question?.points ?? 10);
  const [attachments, setAttachments] = useState<AttachmentDTO[]>(content.attachments ?? []);

  if (readOnly) {
    return (
      <div className="bg-[#F8FAFC] rounded-xl p-4 border border-gray-100">
        <div className="flex items-center gap-2 text-sm font-semibold text-[#111827]">
          <FileText className="w-4 h-4 text-[#1E88E5]" /> {content.orderIndex}. {content.title}
        </div>
        <p className="text-sm text-[#374151] mt-2 whitespace-pre-wrap">{content.content}</p>
        {attachments.length > 0 && (
          <div className="mt-3 space-y-1.5">
            <AttachmentsHeader count={attachments.length} />
            <AttachmentList attachments={attachments} />
          </div>
        )}
        {question && (
          <div className="mt-3 rounded-xl bg-[#FFFBEB] border border-[#FDE68A] p-3 text-sm">
            <div className="font-semibold text-[#92400E] flex items-center gap-1.5"><HelpCircle className="w-4 h-4" /> {question.statement}</div>
            <div className="text-[#92400E] mt-1">Resposta: <strong>{question.correctAnswer}</strong> · {question.points} pts</div>
            {question.explanation && <div className="text-[#B45309] mt-1">{question.explanation}</div>}
          </div>
        )}
      </div>
    );
  }

  return (
    <div className="bg-[#F8FAFC] rounded-xl p-4 border border-gray-100 space-y-2">
      <div className="grid grid-cols-[64px_1fr] gap-2">
        <input type="number" min={0} className={inputClass} value={order} onChange={(e) => setOrder(Number(e.target.value))} title="Ordem" />
        <input className={inputClass} value={title} onChange={(e) => setTitle(e.target.value)} placeholder="Título" />
      </div>
      <textarea className={`${inputClass} min-h-24`} value={text} onChange={(e) => setText(e.target.value)} placeholder="Texto / material da aula" />
      <div className="space-y-1.5">
        <div className="flex items-center justify-between">
          <AttachmentsHeader count={attachments.length} />
          <FileUploadButton
            uploadPath={`/lessons/content/${content.id}/files`}
            onUploaded={(attachment) => setAttachments((list) => [...list, attachment])}
          />
        </div>
        <AttachmentList
          attachments={attachments}
          canDelete
          onDeleted={(id) => setAttachments((list) => list.filter((a) => a.id !== id))}
        />
      </div>
      <div className="flex flex-wrap justify-end gap-2">
        <button onClick={() => setShowQuestion(!showQuestion)}
                className="mr-auto px-3 py-2 rounded-xl text-xs border border-[#FDE68A] text-[#B45309] bg-[#FFFBEB] flex items-center gap-1.5">
          <HelpCircle className="w-3.5 h-3.5" /> {question ? 'Questão de fixação' : 'Adicionar questão'}
        </button>
        <button disabled={saving} onClick={() => { if (confirm('Remover este conteúdo?')) void run(() => deleteContent(content.id), 'Conteúdo removido.'); }}
                className="px-3 py-2 rounded-xl text-xs border border-gray-200 text-[#EF4444] hover:bg-[#FEF2F2]">
          <Trash2 className="w-3.5 h-3.5" />
        </button>
        <button disabled={saving || !title.trim() || !text.trim()} onClick={() => run(() => updateContent(content.id, { title, content: text, orderIndex: order }), 'Conteúdo salvo.')}
                className="px-3 py-2 rounded-xl text-xs bg-[#1E88E5] text-white font-semibold flex items-center gap-1.5 disabled:opacity-50">
          <Save className="w-3.5 h-3.5" /> Salvar
        </button>
      </div>

      {showQuestion && (
        <div className="rounded-xl bg-[#FFFBEB] border border-[#FDE68A] p-3 space-y-2">
          <input className={inputClass} value={statement} onChange={(e) => setStatement(e.target.value)} placeholder="Pergunta" />
          <div className="grid grid-cols-[1fr_90px] gap-2">
            <input className={inputClass} value={answer} onChange={(e) => setAnswer(e.target.value)} placeholder="Resposta correta" />
            <input type="number" min={0} className={inputClass} value={points} onChange={(e) => setPoints(Number(e.target.value))} title="Pontos" />
          </div>
          <textarea className={`${inputClass} min-h-14`} value={explanation} onChange={(e) => setExplanation(e.target.value)} placeholder="Explicação (mostrada após a resposta)" />
          <div className="flex justify-end gap-2">
            {question && (
              <button disabled={saving} onClick={() => run(() => deleteQuestion(content.id), 'Questão removida.')}
                      className="px-3 py-2 rounded-xl text-xs border border-gray-200 text-[#EF4444] bg-white">Remover questão</button>
            )}
            <button disabled={saving || !statement.trim() || !answer.trim()}
                    onClick={() => run(() => saveQuestion(content.id, { statement, correctAnswer: answer, explanation, points }), 'Questão salva.')}
                    className="px-3 py-2 rounded-xl text-xs bg-[#F59E0B] text-white font-semibold disabled:opacity-50">Salvar questão</button>
          </div>
        </div>
      )}
    </div>
  );
}
