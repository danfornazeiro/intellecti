import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { CalendarDays, ChevronLeft, ChevronRight } from 'lucide-react';
import { toast } from 'sonner';
import { formatDate, studentActivities, type WeeklyReviewDTO } from '../../../services/activityService';
import { ListSkeleton } from '../../shared/Skeletons';
import { errorText } from '../../shared/activityUi';
import { ActivityRow } from './ActivityRow';

function isoDate(d: Date) {
  return new Date(d.getTime() - d.getTimezoneOffset() * 60000).toISOString().slice(0, 10);
}

/** Recursos para estudos semanais: revisões valendo pontos com datas para cumprir. */
export function WeeklyReview() {
  const navigate = useNavigate();
  const [reference, setReference] = useState(() => new Date());
  const [week, setWeek] = useState<WeeklyReviewDTO | null>(null);

  useEffect(() => {
    setWeek(null);
    studentActivities.weekly(isoDate(reference)).then(setWeek).catch((e) => { toast.error(errorText(e)); });
  }, [reference]);

  const shift = (days: number) => setReference((d) => new Date(d.getTime() + days * 86400000));
  const percent = week && week.totalPoints > 0 ? Math.round((week.earnedPoints / week.totalPoints) * 100) : 0;

  return (
    <section className="space-y-4">
      <div className="bg-white rounded-2xl border border-gray-100 p-4 space-y-3">
        <div className="flex items-center gap-2">
          <button onClick={() => shift(-7)} className="p-2 rounded-lg hover:bg-gray-50" aria-label="Semana anterior"><ChevronLeft className="w-4 h-4" /></button>
          <div className="flex-1 text-center text-sm font-semibold text-[#111827] flex items-center justify-center gap-2">
            <CalendarDays className="w-4 h-4 text-[#1E88E5]" />
            {week ? `${formatDate(week.weekStart)} – ${formatDate(week.weekEnd)}` : 'Carregando semana...'}
          </div>
          <button onClick={() => shift(7)} className="p-2 rounded-lg hover:bg-gray-50" aria-label="Próxima semana"><ChevronRight className="w-4 h-4" /></button>
        </div>
        {week && week.activities.length > 0 && (
          <div className="space-y-1">
            <div className="flex justify-between text-xs text-[#6B7280]">
              <span>{week.earnedPoints} de {week.totalPoints} pontos · {week.pending} pendente(s)</span>
              <span className="font-bold text-[#1E88E5]">{percent}%</span>
            </div>
            <div className="w-full bg-gray-100 rounded-full h-2">
              <div className="h-2 rounded-full transition-all" style={{ width: `${percent}%`, background: 'linear-gradient(90deg, #F59E0B, #FBBF24)' }} />
            </div>
          </div>
        )}
      </div>

      {week === null ? (
        <ListSkeleton rows={3} />
      ) : week.activities.length === 0 ? (
        <div className="bg-white rounded-2xl border border-dashed border-gray-200 p-8 text-center text-sm text-[#6B7280]">
          Nenhuma revisão semanal para esta semana. Explore as abas de temas!
        </div>
      ) : (
        <div className="bg-white rounded-2xl border border-gray-100 px-3 divide-y divide-gray-100">
          {week.activities.map((activity) => (
            <ActivityRow key={activity.id} activity={activity} showTopic onOpen={() => navigate(`/student/activities/item/${activity.id}`)} />
          ))}
        </div>
      )}
    </section>
  );
}
