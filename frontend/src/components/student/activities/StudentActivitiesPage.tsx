import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { CalendarDays, Flame, FolderOpen, Medal, Star, Trophy } from 'lucide-react';
import { toast } from 'sonner';
import {
  AUDIENCE_LABELS, CATEGORY_LABELS, TYPE_LABELS, studentActivities,
  type ActivityCategory, type ActivityType, type PointsDTO, type TopicDTO,
} from '../../../services/activityService';
import { CardGridSkeleton, SkeletonBlock } from '../../shared/Skeletons';
import { CATEGORY_STYLE, TYPE_STYLE, errorText } from '../../shared/activityUi';
import { WeeklyReview } from './WeeklyReview';

type Tab = ActivityCategory | 'WEEKLY';
const TABS: Tab[] = ['WEEKLY', 'GRAMMAR', 'VOCABULARY', 'SKILLS'];

export function StudentActivitiesPage() {
  const navigate = useNavigate();
  const [tab, setTab] = useState<Tab>(() => (sessionStorage.getItem('student-activities-tab') as Tab) || 'WEEKLY');
  const [topics, setTopics] = useState<TopicDTO[] | null>(null);

  useEffect(() => {
    try { sessionStorage.setItem('student-activities-tab', tab); } catch { /* ignore */ }
    if (tab === 'WEEKLY') return;
    setTopics(null);
    studentActivities.listTopics(tab).then(setTopics).catch((e) => { toast.error(errorText(e)); setTopics([]); });
  }, [tab]);

  return (
    <div className="p-4 lg:p-6 max-w-6xl mx-auto space-y-5">
      <div>
        <h1 className="text-2xl font-bold text-[#111827]">Atividades</h1>
        <p className="text-sm text-[#6B7280]">Explicações, vídeos, exercícios, jogos e quizzes por tema.</p>
      </div>

      <PointsBar />

      <div className="flex gap-2 overflow-x-auto pb-1" role="tablist">
        {TABS.map((t) => {
          const active = tab === t;
          return (
            <button key={t} role="tab" aria-selected={active} onClick={() => setTab(t)}
                    className={`px-4 py-2 rounded-xl text-sm font-semibold whitespace-nowrap border transition-colors ${active ? 'bg-[#081774] text-white border-[#081774]' : 'bg-white text-[#6B7280] border-gray-200 hover:border-[#081774]'}`}>
              {t === 'WEEKLY' ? <span className="inline-flex items-center gap-1.5"><CalendarDays className="w-4 h-4" /> Desta semana</span> : CATEGORY_LABELS[t]}
            </button>
          );
        })}
      </div>

      {tab === 'WEEKLY' ? (
        <WeeklyReview />
      ) : topics === null ? (
        <CardGridSkeleton />
      ) : topics.length === 0 ? (
        <div className="bg-white rounded-2xl border border-dashed border-gray-200 p-10 text-center">
          <FolderOpen className="w-10 h-10 mx-auto text-gray-300 mb-3" />
          <p className="font-semibold text-gray-700">Ainda não há atividades em {CATEGORY_LABELS[tab]}</p>
          <p className="text-sm text-[#6B7280]">Quando o professor publicar, elas aparecem aqui.</p>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-4">
          {topics.map((topic) => {
            const style = CATEGORY_STYLE[topic.category];
            return (
              <button key={topic.id} onClick={() => navigate(`/student/activities/topic/${topic.id}`)}
                      className="text-left bg-white rounded-2xl p-5 border border-gray-100 shadow-[0_2px_12px_rgba(0,0,0,0.04)] hover:border-[#1E88E5]/40 hover:shadow-[0_4px_20px_rgba(30,136,229,0.08)] transition-all">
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
                </div>
              </button>
            );
          })}
        </div>
      )}
    </div>
  );
}

function PointsBar() {
  const [points, setPoints] = useState<PointsDTO | null>(null);
  const [ranking, setRanking] = useState<PointsDTO[] | null>(null);
  const [showRanking, setShowRanking] = useState(false);

  useEffect(() => {
    studentActivities.points().then(setPoints).catch(() => undefined);
  }, []);
  useEffect(() => {
    if (showRanking && !ranking) studentActivities.ranking().then(setRanking).catch(() => setRanking([]));
  }, [showRanking, ranking]);

  const stats = [
    { icon: Star, label: 'Pontos', value: points?.totalPoints, color: '#F59E0B' },
    { icon: Medal, label: 'Posição', value: points ? `${points.rank}º` : undefined, color: '#1E88E5' },
    { icon: CalendarDays, label: 'Revisões semanais', value: points?.weeklyReviewPoints, color: '#081774' },
    { icon: Flame, label: 'Dias seguidos', value: points?.streak, color: '#EF4444' },
  ];

  return (
    <section className="space-y-3">
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-3">
        {stats.map(({ icon: Icon, label, value, color }) => (
          <div key={label} className="bg-white rounded-2xl border border-gray-100 p-4 flex items-center gap-3">
            <div className="w-9 h-9 rounded-xl flex items-center justify-center" style={{ background: `${color}15`, color }}><Icon className="w-5 h-5" /></div>
            <div>
              {points ? <div className="text-xl font-bold text-[#111827]">{value}</div> : <SkeletonBlock className="h-6 w-10" />}
              <div className="text-xs text-[#6B7280]">{label}</div>
            </div>
          </div>
        ))}
      </div>
      <button onClick={() => setShowRanking(!showRanking)} className="inline-flex items-center gap-1.5 text-sm font-semibold text-[#1E88E5]">
        <Trophy className="w-4 h-4" /> {showRanking ? 'Ocultar ranking' : 'Ver ranking da turma'}
      </button>
      {showRanking && (
        <div className="bg-white rounded-2xl border border-gray-100 p-4">
          {ranking === null ? (
            <div className="space-y-2">{[0, 1, 2].map((i) => <SkeletonBlock key={i} className="h-7" />)}</div>
          ) : (
            <ol className="divide-y divide-gray-100">
              {ranking.map((p) => (
                <li key={p.studentId} className={`flex items-center gap-3 py-2 text-sm ${p.username === points?.username ? 'font-bold text-[#1E88E5]' : 'text-[#111827]'}`}>
                  <span className="w-6 text-center">{p.rank}º</span>
                  <span className="flex-1 truncate">{p.firstName || p.username}</span>
                  <span className="text-[#B45309] font-bold">{p.totalPoints} pts</span>
                </li>
              ))}
            </ol>
          )}
        </div>
      )}
    </section>
  );
}
