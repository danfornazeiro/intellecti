import { useCallback, useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { CalendarDays, FolderOpen, FolderPlus, Loader2, Trash2, Trophy, X } from 'lucide-react';
import { toast } from 'sonner';
import {
  AUDIENCE_LABELS, CATEGORY_LABELS, TYPE_LABELS, teacherActivities,
  type ActivityAudience, type ActivityCategory, type ActivityType, type TopicDTO,
} from '../../../services/activityService';
import { CardGridSkeleton } from '../../shared/Skeletons';
import { CATEGORY_STYLE, TYPE_STYLE, errorText, inputClass } from '../../shared/activityUi';
import { WeeklyPanel } from './WeeklyPanel';

type Tab = ActivityCategory | 'WEEKLY';
const TABS: Tab[] = ['GRAMMAR', 'VOCABULARY', 'SKILLS', 'WEEKLY'];

export function ActivitiesPage() {
  const navigate = useNavigate();
  const [tab, setTab] = useState<Tab>(() => (sessionStorage.getItem('teacher-activities-tab') as Tab) || 'GRAMMAR');
  const [topics, setTopics] = useState<TopicDTO[] | null>(null);
  const [showCreate, setShowCreate] = useState(false);
  const [creatingExamples, setCreatingExamples] = useState(false);

  const createExamples = async () => {
    setCreatingExamples(true);
    try {
      const created = await teacherActivities.createExamples();
      toast.success(created.length ? `${created.length} pasta(s) de exemplo criada(s): Present Perfect e Wild Animals.` : 'As pastas de exemplo já existem.');
      if (tab !== 'WEEKLY') await load(tab);
    } catch (error) {
      toast.error(errorText(error));
    } finally {
      setCreatingExamples(false);
    }
  };

  const load = useCallback(async (category: ActivityCategory) => {
    setTopics(null);
    try {
      setTopics(await teacherActivities.listTopics(category));
    } catch (error) {
      toast.error(errorText(error));
      setTopics([]);
    }
  }, []);

  useEffect(() => {
    try { sessionStorage.setItem('teacher-activities-tab', tab); } catch { /* ignore */ }
    if (tab !== 'WEEKLY') void load(tab);
  }, [tab, load]);

  const removeTopic = async (topic: TopicDTO) => {
    if (!confirm(`Excluir a pasta "${topic.title}" e todas as suas atividades?`)) return;
    try {
      await teacherActivities.deleteTopic(topic.id);
      toast.success('Pasta excluída.');
      setTopics((list) => list?.filter((t) => t.id !== topic.id) ?? null);
    } catch (error) {
      toast.error(errorText(error));
    }
  };

  return (
    <div className="p-4 lg:p-6 max-w-7xl mx-auto space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold text-[#111827]">Atividades</h1>
          <p className="text-sm text-[#6B7280]">Organize os materiais por aba e por pasta de tema.</p>
        </div>
        {tab !== 'WEEKLY' && (
          <button onClick={() => setShowCreate(true)}
                  className="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl text-sm font-semibold text-white bg-[#081774] hover:opacity-90">
            <FolderPlus className="w-4 h-4" /> Nova pasta
          </button>
        )}
      </div>

      <div className="flex gap-2 overflow-x-auto pb-1" role="tablist">
        {TABS.map((t) => {
          const active = tab === t;
          return (
            <button key={t} role="tab" aria-selected={active} onClick={() => setTab(t)}
                    className={`px-4 py-2 rounded-xl text-sm font-semibold whitespace-nowrap border transition-colors ${active ? 'bg-[#081774] text-white border-[#081774]' : 'bg-white text-[#6B7280] border-gray-200 hover:border-[#081774]'}`}>
              {t === 'WEEKLY' ? <span className="inline-flex items-center gap-1.5"><CalendarDays className="w-4 h-4" /> Revisão semanal</span> : CATEGORY_LABELS[t]}
            </button>
          );
        })}
      </div>

      {tab === 'WEEKLY' ? (
        <WeeklyPanel />
      ) : topics === null ? (
        <CardGridSkeleton />
      ) : topics.length === 0 ? (
        <div className="bg-white rounded-2xl border border-dashed border-gray-200 p-10 text-center">
          <FolderOpen className="w-10 h-10 mx-auto text-gray-300 mb-3" />
          <p className="font-semibold text-gray-700">Nenhuma pasta em {CATEGORY_LABELS[tab]}</p>
          <p className="text-sm text-[#6B7280] mb-4">Crie uma pasta de tema, ex.: "Present Perfect" ou "Wild Animals".</p>
          <div className="flex flex-wrap justify-center gap-2">
            <button onClick={() => setShowCreate(true)} className="px-4 py-2 rounded-xl text-sm font-semibold bg-[#1E88E5] text-white">Criar pasta</button>
            <button disabled={creatingExamples} onClick={createExamples}
                    className="px-4 py-2 rounded-xl text-sm font-semibold border border-gray-200 text-[#374151] hover:bg-gray-50 inline-flex items-center gap-2">
              {creatingExamples && <Loader2 className="w-4 h-4 animate-spin" />} Criar pastas de exemplo
            </button>
          </div>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-4">
          {topics.map((topic) => {
            const style = CATEGORY_STYLE[topic.category];
            return (
              <div key={topic.id} className="bg-white rounded-2xl p-5 border border-gray-100 shadow-[0_2px_12px_rgba(0,0,0,0.04)] hover:shadow-[0_4px_20px_rgba(0,0,0,0.08)] transition-shadow flex flex-col">
                <div className="flex items-start justify-between gap-2 mb-2">
                  <div className="w-10 h-10 rounded-xl flex items-center justify-center" style={{ background: style.bg, color: style.color }}>
                    <FolderOpen className="w-5 h-5" />
                  </div>
                  <span className="text-xs font-semibold px-2 py-1 rounded-lg bg-gray-100 text-[#6B7280]">{AUDIENCE_LABELS[topic.audience]}</span>
                </div>
                <h3 className="text-base font-bold text-[#111827]">{topic.title}</h3>
                {topic.description && <p className="text-sm text-[#6B7280] line-clamp-2 mt-1">{topic.description}</p>}
                <div className="flex flex-wrap gap-1.5 mt-3">
                  {(Object.entries(topic.countByType) as [ActivityType, number][]).map(([type, count]) => {
                    const t = TYPE_STYLE[type];
                    const Icon = t.icon;
                    return (
                      <span key={type} title={TYPE_LABELS[type]} className="inline-flex items-center gap-1 text-xs px-2 py-0.5 rounded-lg" style={{ background: t.bg, color: t.color }}>
                        <Icon className="w-3 h-3" /> {count}
                      </span>
                    );
                  })}
                  {topic.activityCount === 0 && <span className="text-xs text-[#9CA3AF]">Pasta vazia</span>}
                </div>
                <div className="flex gap-2 mt-auto pt-4">
                  <button onClick={() => navigate(`/teacher/activities/${topic.id}`)}
                          className="flex-1 py-2 rounded-xl text-sm font-semibold border border-gray-200 text-[#1E88E5] hover:bg-[#EFF6FF]">
                    Abrir pasta
                  </button>
                  <button onClick={() => removeTopic(topic)} title="Excluir pasta"
                          className="w-10 flex items-center justify-center rounded-xl border border-gray-200 text-[#9CA3AF] hover:text-[#EF4444] hover:bg-[#FEF2F2]">
                    <Trash2 className="w-4 h-4" />
                  </button>
                </div>
              </div>
            );
          })}
        </div>
      )}

      {tab !== 'WEEKLY' && <RankingCard />}

      {showCreate && tab !== 'WEEKLY' && (
        <TopicFormModal
          category={tab}
          onClose={() => setShowCreate(false)}
          onSaved={(topic) => { setShowCreate(false); navigate(`/teacher/activities/${topic.id}`); }}
        />
      )}
    </div>
  );
}

function RankingCard() {
  const [ranking, setRanking] = useState<Awaited<ReturnType<typeof teacherActivities.ranking>> | null>(null);
  useEffect(() => {
    teacherActivities.ranking().then(setRanking).catch(() => setRanking([]));
  }, []);
  if (ranking && ranking.length === 0) return null;
  return (
    <section className="bg-white rounded-2xl border border-gray-100 p-5">
      <h2 className="text-base font-bold text-[#111827] flex items-center gap-2 mb-3"><Trophy className="w-5 h-5 text-[#F59E0B]" /> Ranking de pontos</h2>
      {ranking === null ? (
        <div className="space-y-2">{[0, 1, 2].map((i) => <div key={i} className="h-8 rounded-lg bg-gray-100 animate-pulse" />)}</div>
      ) : (
        <ol className="divide-y divide-gray-100">
          {ranking.slice(0, 10).map((p) => (
            <li key={p.studentId} className="flex items-center gap-3 py-2 text-sm">
              <span className="w-6 text-center font-bold text-[#6B7280]">{p.rank}º</span>
              <span className="flex-1 truncate text-[#111827]">{[p.firstName, p.lastName].filter(Boolean).join(' ') || p.username}</span>
              <span className="text-xs text-[#6B7280] hidden sm:inline">{p.activityPoints} atividades · {p.assignmentPoints} planos</span>
              <span className="font-bold text-[#B45309]">{p.totalPoints} pts</span>
            </li>
          ))}
        </ol>
      )}
    </section>
  );
}

interface TopicFormModalProps {
  category: ActivityCategory;
  topic?: TopicDTO;
  onClose: () => void;
  onSaved: (topic: TopicDTO) => void;
}

export function TopicFormModal({ category, topic, onClose, onSaved }: TopicFormModalProps) {
  const [title, setTitle] = useState(topic?.title ?? '');
  const [description, setDescription] = useState(topic?.description ?? '');
  const [audience, setAudience] = useState<ActivityAudience>(topic?.audience ?? 'ALL');
  const [cat, setCat] = useState<ActivityCategory>(topic?.category ?? category);
  const [saving, setSaving] = useState(false);

  const save = async () => {
    setSaving(true);
    try {
      const body = { category: cat, title, description, audience };
      onSaved(topic ? await teacherActivities.updateTopic(topic.id, body) : await teacherActivities.createTopic(body));
      toast.success(topic ? 'Pasta atualizada.' : 'Pasta criada.');
    } catch (error) {
      toast.error(errorText(error));
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="fixed inset-0 bg-black/40 z-50 flex items-center justify-center p-4" onClick={onClose}>
      <div className="bg-white rounded-2xl w-full max-w-md p-6 space-y-4 shadow-2xl" onClick={(e) => e.stopPropagation()}>
        <div className="flex items-center justify-between">
          <h2 className="text-lg font-bold text-[#111827]">{topic ? 'Editar pasta' : 'Nova pasta de tema'}</h2>
          <button onClick={onClose} aria-label="Fechar" className="text-[#6B7280]"><X className="w-5 h-5" /></button>
        </div>
        <label className="block text-xs font-semibold text-[#6B7280]">Aba
          <select className={`${inputClass} mt-1`} value={cat} onChange={(e) => setCat(e.target.value as ActivityCategory)}>
            {(Object.keys(CATEGORY_LABELS) as ActivityCategory[]).map((c) => <option key={c} value={c}>{CATEGORY_LABELS[c]}</option>)}
          </select>
        </label>
        <label className="block text-xs font-semibold text-[#6B7280]">Tema
          <input className={`${inputClass} mt-1`} value={title} onChange={(e) => setTitle(e.target.value)} placeholder="Ex.: Present Perfect" autoFocus />
        </label>
        <label className="block text-xs font-semibold text-[#6B7280]">Descrição
          <textarea className={`${inputClass} mt-1 min-h-20`} value={description} onChange={(e) => setDescription(e.target.value)} />
        </label>
        <label className="block text-xs font-semibold text-[#6B7280]">Público
          <select className={`${inputClass} mt-1`} value={audience} onChange={(e) => setAudience(e.target.value as ActivityAudience)}>
            {(Object.keys(AUDIENCE_LABELS) as ActivityAudience[]).map((a) => <option key={a} value={a}>{AUDIENCE_LABELS[a]}</option>)}
          </select>
        </label>
        <div className="flex justify-end gap-2 pt-2">
          <button onClick={onClose} className="px-4 py-2 rounded-xl text-sm border border-gray-200 text-[#6B7280]">Cancelar</button>
          <button disabled={saving || !title.trim()} onClick={save}
                  className="px-4 py-2 rounded-xl text-sm font-semibold bg-[#1E88E5] text-white disabled:opacity-50 inline-flex items-center gap-2">
            {saving && <Loader2 className="w-4 h-4 animate-spin" />} Salvar
          </button>
        </div>
      </div>
    </div>
  );
}
