import { useEffect, useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { ArrowRight, BookOpen, CalendarDays, ChevronLeft, ChevronRight, Clock, Flame, Medal, Star } from 'lucide-react';
import type { NavigationProps } from '../../App';
import { fetchStudentMe, type StudentResponseGetAllDTO } from '../../services/userService';
import { fetchStudentAssignments, type AssignmentStudentResponseDTO } from '../../services/StudentAssignmentService';
import { formatDate, studentActivities, type PointsDTO, type WeeklyReviewDTO } from '../../services/activityService';
import { SkeletonBlock, StatsSkeleton } from '../shared/Skeletons';

function toIso(d: Date) {
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
}

function daysUntil(iso: string) {
  const [y, m, d] = iso.split('-').map(Number);
  const target = new Date(y, m - 1, d);
  const today = new Date();
  today.setHours(0, 0, 0, 0);
  return Math.round((target.getTime() - today.getTime()) / 86400000);
}

function dueLabel(iso: string) {
  const days = daysUntil(iso);
  if (days < 0) return 'Prazo encerrado';
  if (days === 0) return 'Hoje';
  if (days === 1) return 'Amanhã';
  return formatDate(iso);
}

export function StudentDashboard(_props: NavigationProps) {
  const navigate = useNavigate();
  const [me, setMe] = useState<StudentResponseGetAllDTO | null>(null);
  const [assignments, setAssignments] = useState<AssignmentStudentResponseDTO[] | null>(null);
  const [points, setPoints] = useState<PointsDTO | null>(null);
  const [week, setWeek] = useState<WeeklyReviewDTO | null>(null);
  const [calendarMonth, setCalendarMonth] = useState(() => new Date());

  useEffect(() => {
    fetchStudentMe().then(setMe).catch(() => undefined);
    fetchStudentAssignments().then(setAssignments).catch(() => setAssignments([]));
    studentActivities.points().then(setPoints).catch(() => undefined);
    studentActivities.weekly().then(setWeek).catch(() => undefined);
  }, []);

  const loggedDays = useMemo(() => new Set(me?.loggedDays ?? []), [me]);
  const overall = assignments && assignments.length > 0
    ? Math.round(assignments.reduce((sum, a) => sum + (a.percentage ?? 0), 0) / assignments.length)
    : 0;

  const deadlines = useMemo(() => {
    const items = [
      ...(assignments ?? []).filter((a) => !a.completed).map((a) => ({
        id: a.id, title: a.studyPlanTitle, due: a.dueDate, kind: 'Plano de estudo', progress: a.percentage,
        open: () => navigate(`/student/assignment/${a.id}`),
      })),
      ...(week?.activities ?? []).filter((a) => !a.mySubmission && a.dueDate && !a.closed).map((a) => ({
        id: a.id, title: a.title, due: a.dueDate as string, kind: `Revisão semanal · ${a.maxScore} pts`, progress: null as number | null,
        open: () => navigate(`/student/activities/item/${a.id}`),
      })),
    ];
    return items.filter((i) => daysUntil(i.due) >= 0).sort((a, b) => a.due.localeCompare(b.due)).slice(0, 5);
  }, [assignments, week, navigate]);

  const year = calendarMonth.getFullYear();
  const month = calendarMonth.getMonth();
  const daysInMonth = new Date(year, month + 1, 0).getDate();
  const firstWeekday = new Date(year, month, 1).getDay();
  const todayIso = toIso(new Date());
  const loading = !me || !assignments || !points;
  const name = me?.firstName || me?.username || localStorage.getItem('username') || '';
  const continueAssignment = (assignments ?? []).find((a) => !a.completed);

  return (
    <div className="p-4 lg:p-6 max-w-7xl mx-auto space-y-6">
      <div>
        <h1 className="text-xl lg:text-2xl" style={{ fontWeight: 700, color: '#111827' }}>Olá, {name}! 👋</h1>
        <p className="text-sm text-[#6B7280]">Continue de onde parou e mantenha sua sequência.</p>
      </div>

      {loading ? <StatsSkeleton /> : (
        <div className="grid grid-cols-2 lg:grid-cols-4 gap-3 lg:gap-4">
          {[
            { icon: Flame, label: 'Dias seguidos', value: me.streak ?? 0, color: '#EF4444', bg: '#FEF2F2' },
            { icon: Star, label: 'Pontos', value: points.totalPoints, color: '#F59E0B', bg: '#FFFBEB' },
            { icon: Medal, label: 'Posição no ranking', value: `${points.rank}º`, color: '#1E88E5', bg: '#EFF6FF' },
            { icon: BookOpen, label: 'Planos concluídos', value: `${assignments.filter((a) => a.completed).length}/${assignments.length}`, color: '#22C55E', bg: '#F0FDF4' },
          ].map(({ icon: Icon, label, value, color, bg }) => (
            <div key={label} className="bg-white rounded-2xl p-4 lg:p-5 border border-gray-50 shadow-[0_2px_16px_rgba(0,0,0,0.06)]">
              <div className="w-10 h-10 rounded-xl flex items-center justify-center mb-3" style={{ background: bg }}><Icon className="w-5 h-5" style={{ color }} /></div>
              <div className="text-2xl font-bold text-[#111827]">{value}</div>
              <div className="text-sm text-[#6B7280]">{label}</div>
            </div>
          ))}
        </div>
      )}

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-4">
        <section className="lg:col-span-2 space-y-4">
          {continueAssignment && (
            <button onClick={() => navigate(`/student/assignment/${continueAssignment.id}`)}
                    className="w-full text-left rounded-2xl p-5 text-white flex items-center gap-4"
                    style={{ background: 'linear-gradient(135deg, #081774, #1E88E5)' }}>
              <div className="flex-1 min-w-0">
                <div className="text-xs uppercase tracking-wider opacity-80">Continuar estudando</div>
                <div className="text-lg font-bold truncate">{continueAssignment.studyPlanTitle}</div>
                <div className="w-full bg-white/20 rounded-full h-2 mt-2">
                  <div className="h-2 rounded-full bg-white" style={{ width: `${continueAssignment.percentage}%` }} />
                </div>
                <div className="text-xs mt-1 opacity-80">{continueAssignment.percentage}% · prazo {formatDate(continueAssignment.dueDate)}</div>
              </div>
              <ArrowRight className="w-6 h-6 flex-shrink-0" />
            </button>
          )}

          <div className="bg-white rounded-2xl p-5 border border-gray-50 shadow-[0_2px_16px_rgba(0,0,0,0.06)]">
            <div className="flex items-center justify-between mb-3">
              <h2 className="text-base font-semibold text-[#111827] flex items-center gap-2"><Clock className="w-4 h-4 text-[#1E88E5]" /> Próximos prazos</h2>
              <button onClick={() => navigate('/student/activities')} className="text-sm text-[#1E88E5] font-semibold">Atividades</button>
            </div>
            {loading || !week ? (
              <div className="space-y-2">{[0, 1, 2].map((i) => <SkeletonBlock key={i} className="h-12" />)}</div>
            ) : deadlines.length === 0 ? (
              <p className="text-sm text-[#9CA3AF]">Nada pendente por enquanto. 🎉</p>
            ) : (
              <ul className="divide-y divide-gray-100">
                {deadlines.map((d) => {
                  const urgent = daysUntil(d.due) <= 1;
                  return (
                    <li key={d.id}>
                      <button onClick={d.open} className="w-full text-left py-2.5 flex items-center gap-3">
                        <div className="flex-1 min-w-0">
                          <div className="text-sm font-semibold text-[#111827] truncate">{d.title}</div>
                          <div className="text-xs text-[#6B7280]">{d.kind}{d.progress !== null && ` · ${d.progress}%`}</div>
                        </div>
                        <span className={`text-xs font-semibold px-2 py-1 rounded-lg ${urgent ? 'bg-[#FEF2F2] text-[#EF4444]' : 'bg-gray-100 text-[#6B7280]'}`}>{dueLabel(d.due)}</span>
                      </button>
                    </li>
                  );
                })}
              </ul>
            )}
          </div>

          {week && week.activities.length > 0 && (
            <button onClick={() => navigate('/student/activities')}
                    className="w-full text-left bg-white rounded-2xl p-5 border border-gray-50 shadow-[0_2px_16px_rgba(0,0,0,0.06)]">
              <div className="flex items-center justify-between text-sm">
                <span className="font-semibold text-[#111827] flex items-center gap-2"><CalendarDays className="w-4 h-4 text-[#081774]" /> Revisão da semana</span>
                <span className="font-bold text-[#B45309]">{week.earnedPoints}/{week.totalPoints} pts</span>
              </div>
              <div className="w-full bg-gray-100 rounded-full h-2 mt-2">
                <div className="h-2 rounded-full bg-[#F59E0B]" style={{ width: `${week.totalPoints ? (week.earnedPoints / week.totalPoints) * 100 : 0}%` }} />
              </div>
            </button>
          )}
        </section>

        <section className="bg-white rounded-2xl p-5 border border-gray-50 shadow-[0_2px_16px_rgba(0,0,0,0.06)] space-y-4">
          <div className="flex items-center justify-between">
            <h2 className="text-base font-semibold text-[#111827] flex items-center gap-2"><Flame className="w-4 h-4 text-[#EF4444]" /> Sequência</h2>
            <span className="text-sm font-bold text-[#EF4444]">{me?.streak ?? 0} {(me?.streak ?? 0) === 1 ? 'dia' : 'dias'}</span>
          </div>
          <div className="flex items-center justify-between">
            <button onClick={() => setCalendarMonth(new Date(year, month - 1, 1))} className="p-1.5 rounded-lg hover:bg-gray-50" aria-label="Mês anterior"><ChevronLeft className="w-4 h-4" /></button>
            <span className="text-sm font-semibold">{(() => { const label = calendarMonth.toLocaleDateString('pt-BR', { month: 'long', year: 'numeric' }); return label.charAt(0).toUpperCase() + label.slice(1); })()}</span>
            <button onClick={() => setCalendarMonth(new Date(year, month + 1, 1))} className="p-1.5 rounded-lg hover:bg-gray-50" aria-label="Próximo mês"><ChevronRight className="w-4 h-4" /></button>
          </div>
          <div className="grid grid-cols-7 gap-1 text-center text-xs">
            {['D', 'S', 'T', 'Q', 'Q', 'S', 'S'].map((d, i) => <div key={i} className="text-[#9CA3AF] font-semibold">{d}</div>)}
            {Array.from({ length: firstWeekday }).map((_, i) => <div key={`e${i}`} />)}
            {Array.from({ length: daysInMonth }, (_, i) => {
              const iso = toIso(new Date(year, month, i + 1));
              const active = loggedDays.has(iso);
              const isToday = iso === todayIso;
              return (
                <div key={iso} title={active ? 'Você estudou neste dia' : undefined}
                     className={`aspect-square rounded-lg flex items-center justify-center ${active ? 'bg-[#EF4444] text-white font-bold' : 'text-[#374151]'} ${isToday ? 'ring-2 ring-[#1E88E5]' : ''}`}>
                  {i + 1}
                </div>
              );
            })}
          </div>
          <div className="text-center">
            <div className="text-3xl font-extrabold text-[#111827]">{overall}%</div>
            <div className="text-xs text-[#6B7280]">Progresso médio nos planos de estudo</div>
          </div>
        </section>
      </div>
    </div>
  );
}
