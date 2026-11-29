import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { ArrowLeft } from 'lucide-react';
import { toast } from 'sonner';
import { ACTIVITY_TYPES, AUDIENCE_LABELS, CATEGORY_LABELS, TYPE_LABELS, studentActivities, type TopicDTO } from '../../../services/activityService';
import { DetailSkeleton } from '../../shared/Skeletons';
import { TYPE_STYLE, errorText } from '../../shared/activityUi';
import { ActivityRow } from './ActivityRow';

export function StudentTopicView() {
  const { topicId = '' } = useParams<{ topicId: string }>();
  const navigate = useNavigate();
  const [topic, setTopic] = useState<TopicDTO | null>(null);

  useEffect(() => {
    studentActivities.getTopic(topicId).then(setTopic).catch((e) => { toast.error(errorText(e)); navigate('/student/activities'); });
  }, [topicId, navigate]);

  if (!topic) return <div className="p-4 lg:p-6 max-w-5xl mx-auto"><DetailSkeleton /></div>;

  const activities = topic.activities ?? [];
  const done = activities.filter((a) => a.mySubmission).length;

  return (
    <div className="p-4 lg:p-6 max-w-5xl mx-auto space-y-5">
      <button onClick={() => navigate('/student/activities')} className="inline-flex items-center gap-2 text-sm text-[#6B7280] hover:text-[#111827]">
        <ArrowLeft className="w-4 h-4" /> Voltar
      </button>
      <header className="bg-white rounded-2xl border border-gray-100 p-5 space-y-2">
        <div className="text-xs font-semibold uppercase tracking-wider text-[#1E88E5]">{CATEGORY_LABELS[topic.category]} · {AUDIENCE_LABELS[topic.audience]}</div>
        <h1 className="text-2xl font-bold text-[#111827]">{topic.title}</h1>
        {topic.description && <p className="text-sm text-[#6B7280]">{topic.description}</p>}
        <div className="text-xs text-[#6B7280]">{done} de {activities.length} atividades feitas</div>
        <div className="w-full bg-gray-100 rounded-full h-2">
          <div className="h-2 rounded-full bg-[#22C55E] transition-all" style={{ width: `${activities.length ? (done / activities.length) * 100 : 0}%` }} />
        </div>
      </header>

      {ACTIVITY_TYPES.map((type) => {
        const items = activities.filter((a) => a.type === type);
        if (items.length === 0) return null;
        const style = TYPE_STYLE[type];
        return (
          <section key={type} className="bg-white rounded-2xl border border-gray-100 p-4">
            <h2 className="text-sm font-bold mb-1" style={{ color: style.color }}>{TYPE_LABELS[type]}</h2>
            <div className="divide-y divide-gray-100">
              {items.map((activity) => (
                <ActivityRow key={activity.id} activity={activity} onOpen={() => navigate(`/student/activities/item/${activity.id}`)} />
              ))}
            </div>
          </section>
        );
      })}
    </div>
  );
}
