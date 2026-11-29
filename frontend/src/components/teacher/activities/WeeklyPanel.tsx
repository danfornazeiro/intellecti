import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { CalendarDays, ChevronLeft, ChevronRight, Users } from 'lucide-react';
import { toast } from 'sonner';
import { TYPE_LABELS, formatDate, teacherActivities, type TeacherWeeklyActivityDTO } from '../../../services/activityService';
import { ListSkeleton } from '../../shared/Skeletons';
import { TypeBadge, errorText } from '../../shared/activityUi';

function isoDate(d: Date) {
  const local = new Date(d.getTime() - d.getTimezoneOffset() * 60000);
  return local.toISOString().slice(0, 10);
}

export function WeeklyPanel() {
  const navigate = useNavigate();
  const [reference, setReference] = useState(() => new Date());
  const [items, setItems] = useState<TeacherWeeklyActivityDTO[] | null>(null);

  useEffect(() => {
    setItems(null);
    teacherActivities.weekly(isoDate(reference)).then(setItems).catch((e) => { toast.error(errorText(e)); setItems([]); });
  }, [reference]);

  const shift = (days: number) => setReference((d) => new Date(d.getTime() + days * 86400000));
  const monday = new Date(reference);
  monday.setDate(reference.getDate() - ((reference.getDay() + 6) % 7));
  const sunday = new Date(monday.getTime() + 6 * 86400000);

  return (
    <section className="space-y-4">
      <div className="flex items-center gap-2 bg-white rounded-2xl border border-gray-100 p-3">
        <button onClick={() => shift(-7)} className="p-2 rounded-lg hover:bg-gray-50" aria-label="Semana anterior"><ChevronLeft className="w-4 h-4" /></button>
        <div className="flex-1 text-center text-sm font-semibold text-[#111827] flex items-center justify-center gap-2">
          <CalendarDays className="w-4 h-4 text-[#1E88E5]" />
          {formatDate(isoDate(monday))} – {formatDate(isoDate(sunday))}
        </div>
        <button onClick={() => shift(7)} className="p-2 rounded-lg hover:bg-gray-50" aria-label="Próxima semana"><ChevronRight className="w-4 h-4" /></button>
      </div>
      <p className="text-xs text-[#6B7280]">
        Para criar uma revisão semanal, abra uma pasta, crie a atividade e marque "Revisão semanal" com data de início e prazo.
      </p>
      {items === null ? (
        <ListSkeleton rows={3} />
      ) : items.length === 0 ? (
        <div className="bg-white rounded-2xl border border-dashed border-gray-200 p-8 text-center text-sm text-[#6B7280]">
          Nenhuma atividade de revisão nesta semana.
        </div>
      ) : (
        <div className="space-y-3">
          {items.map(({ activity, submissions }) => (
            <button key={activity.id} onClick={() => navigate(`/teacher/activities/${activity.topicId}?activity=${activity.id}`)}
                    className="w-full text-left bg-white rounded-2xl border border-gray-100 p-4 hover:border-[#1E88E5]/40 flex flex-col sm:flex-row sm:items-center gap-3">
              <div className="flex-1 min-w-0">
                <div className="flex flex-wrap items-center gap-2 mb-1">
                  <TypeBadge type={activity.type} label={TYPE_LABELS[activity.type]} />
                  {activity.status === 'DRAFT' && <span className="text-xs px-2 py-0.5 rounded-lg bg-gray-100 text-[#6B7280]">Rascunho</span>}
                </div>
                <div className="font-semibold text-[#111827] truncate">{activity.title}</div>
                <div className="text-xs text-[#6B7280]">{activity.topicTitle} · {formatDate(activity.availableAt)} até {formatDate(activity.dueDate)}</div>
              </div>
              <div className="flex items-center gap-4 text-sm">
                <span className="font-bold text-[#B45309]">{activity.maxScore} pts</span>
                <span className="inline-flex items-center gap-1 text-[#6B7280]"><Users className="w-4 h-4" /> {submissions} entregas</span>
              </div>
            </button>
          ))}
        </div>
      )}
    </section>
  );
}
