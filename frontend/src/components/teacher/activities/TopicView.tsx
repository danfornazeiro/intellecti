import { useCallback, useEffect, useState } from 'react';
import { useNavigate, useParams, useSearchParams } from 'react-router-dom';
import { ArrowLeft, CalendarDays, Edit2, Eye, EyeOff, Plus, Trash2, Users } from 'lucide-react';
import { toast } from 'sonner';
import {
  ACTIVITY_TYPES, AUDIENCE_LABELS, CATEGORY_LABELS, TYPE_LABELS, formatDate, teacherActivities,
  type ActivityDTO, type ActivityType, type TopicDTO,
} from '../../../services/activityService';
import { DetailSkeleton } from '../../shared/Skeletons';
import { TYPE_STYLE, errorText } from '../../shared/activityUi';
import { TopicFormModal } from './ActivitiesPage';
import { ActivityEditorModal } from './ActivityEditorModal';
import { SubmissionsModal } from './SubmissionsModal';

export function TopicView() {
  const { topicId = '' } = useParams<{ topicId: string }>();
  const navigate = useNavigate();
  const [search, setSearch] = useSearchParams();
  const [topic, setTopic] = useState<TopicDTO | null>(null);
  const [editingTopic, setEditingTopic] = useState(false);
  const [editor, setEditor] = useState<{ type: ActivityType; activity?: ActivityDTO } | null>(null);
  const [submissionsOf, setSubmissionsOf] = useState<ActivityDTO | null>(null);

  const load = useCallback(async () => {
    try {
      const data = await teacherActivities.getTopic(topicId);
      setTopic(data);
      return data;
    } catch (error) {
      toast.error(errorText(error));
      navigate('/teacher/activities');
      return null;
    }
  }, [topicId, navigate]);

  useEffect(() => {
    void load().then((data) => {
      const target = search.get('activity');
      const activity = data?.activities?.find((a) => a.id === target);
      if (activity) setEditor({ type: activity.type, activity });
    });
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [load]);

  const togglePublish = async (activity: ActivityDTO) => {
    try {
      await teacherActivities.updateActivity(activity.id, {
        ...activity,
        instructions: activity.instructions ?? undefined,
        content: activity.content ?? undefined,
        externalUrl: activity.externalUrl ?? undefined,
        status: activity.status === 'PUBLISHED' ? 'DRAFT' : 'PUBLISHED',
      });
      toast.success(activity.status === 'PUBLISHED' ? 'Atividade voltou para rascunho.' : 'Atividade publicada!');
      await load();
    } catch (error) {
      toast.error(errorText(error));
    }
  };

  const remove = async (activity: ActivityDTO) => {
    if (!confirm(`Excluir "${activity.title}"? As entregas dos alunos também serão removidas.`)) return;
    try {
      await teacherActivities.deleteActivity(activity.id);
      toast.success('Atividade excluída.');
      await load();
    } catch (error) {
      toast.error(errorText(error));
    }
  };

  if (!topic) return <div className="p-4 lg:p-6 max-w-6xl mx-auto"><DetailSkeleton /></div>;

  const byType = (type: ActivityType) => (topic.activities ?? []).filter((a) => a.type === type);

  return (
    <div className="p-4 lg:p-6 max-w-6xl mx-auto space-y-5">
      <button onClick={() => navigate('/teacher/activities')} className="inline-flex items-center gap-2 text-sm text-[#6B7280] hover:text-[#111827]">
        <ArrowLeft className="w-4 h-4" /> Voltar para as pastas
      </button>

      <header className="bg-white rounded-2xl border border-gray-100 p-5 flex flex-col sm:flex-row sm:items-start gap-3">
        <div className="flex-1">
          <div className="text-xs font-semibold uppercase tracking-wider text-[#1E88E5]">
            {CATEGORY_LABELS[topic.category]} · {AUDIENCE_LABELS[topic.audience]}
          </div>
          <h1 className="text-2xl font-bold text-[#111827]">{topic.title}</h1>
          {topic.description && <p className="text-sm text-[#6B7280] mt-1">{topic.description}</p>}
        </div>
        <button onClick={() => setEditingTopic(true)} className="inline-flex items-center gap-1.5 px-3 py-2 rounded-xl text-sm border border-gray-200 text-[#374151] hover:bg-gray-50">
          <Edit2 className="w-4 h-4" /> Editar pasta
        </button>
      </header>

      {ACTIVITY_TYPES.map((type) => {
        const style = TYPE_STYLE[type];
        const Icon = style.icon;
        const items = byType(type);
        return (
          <section key={type} className="bg-white rounded-2xl border border-gray-100 p-4">
            <div className="flex items-center justify-between gap-2 mb-3">
              <h2 className="flex items-center gap-2 text-sm font-bold" style={{ color: style.color }}>
                <span className="w-8 h-8 rounded-lg flex items-center justify-center" style={{ background: style.bg }}><Icon className="w-4 h-4" /></span>
                {TYPE_LABELS[type]} <span className="text-[#9CA3AF] font-normal">({items.length})</span>
              </h2>
              <button onClick={() => setEditor({ type })}
                      className="inline-flex items-center gap-1 px-3 py-1.5 rounded-lg text-xs font-semibold border border-gray-200 text-[#1E88E5] hover:bg-[#EFF6FF]">
                <Plus className="w-3.5 h-3.5" /> Adicionar
              </button>
            </div>
            {items.length === 0 ? (
              <p className="text-xs text-[#9CA3AF]">Nenhum item.</p>
            ) : (
              <ul className="divide-y divide-gray-100">
                {items.map((activity) => (
                  <li key={activity.id} className="py-3 flex flex-col sm:flex-row sm:items-center gap-2">
                    <div className="flex-1 min-w-0">
                      <div className="flex flex-wrap items-center gap-2">
                        <span className="font-semibold text-sm text-[#111827]">{activity.title}</span>
                        <span className={`text-xs px-2 py-0.5 rounded-lg ${activity.status === 'PUBLISHED' ? 'bg-[#F0FDF4] text-[#16A34A]' : 'bg-gray-100 text-[#6B7280]'}`}>
                          {activity.status === 'PUBLISHED' ? 'Publicada' : 'Rascunho'}
                        </span>
                        {activity.weeklyReview && <span className="text-xs px-2 py-0.5 rounded-lg bg-[#EEF0FB] text-[#081774] inline-flex items-center gap-1"><CalendarDays className="w-3 h-3" /> Semanal</span>}
                      </div>
                      <div className="text-xs text-[#6B7280] mt-0.5">
                        {activity.maxScore} pts
                        {activity.dueDate && ` · ${formatDate(activity.availableAt)} até ${formatDate(activity.dueDate)}`}
                        {activity.questions.length > 0 && ` · ${activity.questions.length} questões`}
                        {activity.attachments.length > 0 && ` · ${activity.attachments.length} anexo(s)`}
                      </div>
                    </div>
                    <div className="flex gap-1.5">
                      <button onClick={() => setSubmissionsOf(activity)} title="Entregas" className="p-2 rounded-lg border border-gray-200 text-[#6B7280] hover:text-[#1E88E5]"><Users className="w-4 h-4" /></button>
                      <button onClick={() => togglePublish(activity)} title={activity.status === 'PUBLISHED' ? 'Despublicar' : 'Publicar'}
                              className="p-2 rounded-lg border border-gray-200 text-[#6B7280] hover:text-[#16A34A]">
                        {activity.status === 'PUBLISHED' ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
                      </button>
                      <button onClick={() => setEditor({ type, activity })} title="Editar" className="p-2 rounded-lg border border-gray-200 text-[#6B7280] hover:text-[#1E88E5]"><Edit2 className="w-4 h-4" /></button>
                      <button onClick={() => remove(activity)} title="Excluir" className="p-2 rounded-lg border border-gray-200 text-[#9CA3AF] hover:text-[#EF4444]"><Trash2 className="w-4 h-4" /></button>
                    </div>
                  </li>
                ))}
              </ul>
            )}
          </section>
        );
      })}

      {editingTopic && (
        <TopicFormModal category={topic.category} topic={topic} onClose={() => setEditingTopic(false)}
                        onSaved={() => { setEditingTopic(false); void load(); }} />
      )}
      {editor && (
        <ActivityEditorModal
          topicId={topic.id}
          type={editor.type}
          activity={editor.activity}
          onClose={() => { setEditor(null); if (search.has('activity')) setSearch({}, { replace: true }); }}
          onSaved={() => void load()}
        />
      )}
      {submissionsOf && <SubmissionsModal activity={submissionsOf} onClose={() => setSubmissionsOf(null)} />}
    </div>
  );
}
