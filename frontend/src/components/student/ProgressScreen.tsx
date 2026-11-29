import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Award, BookOpen, CalendarDays, CheckCircle2, Clock, Star } from 'lucide-react';
import { Bar, BarChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import type { NavigationProps } from '../../App';
import { fetchStudentAssignments, type AssignmentStudentResponseDTO } from '../../services/StudentAssignmentService';
import { TYPE_LABELS, formatDate, studentActivities, type PointsDTO, type SubmissionDTO } from '../../services/activityService';
import { ListSkeleton, StatsSkeleton } from '../shared/Skeletons';

/** Progresso e notas do aluno: planos de estudo, atividades corrigidas e pontos. */
export function ProgressScreen({ currentView }: NavigationProps) {
  const navigate = useNavigate();
  const [assignments, setAssignments] = useState<AssignmentStudentResponseDTO[] | null>(null);
  const [history, setHistory] = useState<SubmissionDTO[] | null>(null);
  const [points, setPoints] = useState<PointsDTO | null>(null);

  useEffect(() => {
    fetchStudentAssignments().then(setAssignments).catch(() => setAssignments([]));
    studentActivities.history().then(setHistory).catch(() => setHistory([]));
    studentActivities.points().then(setPoints).catch(() => undefined);
  }, []);

  const graded = (history ?? []).filter((s) => s.status === 'GRADED' && s.maxScore > 0);
  const avg = graded.length ? Math.round(graded.reduce((sum, s) => sum + ((s.score ?? 0) / s.maxScore) * 100, 0) / graded.length) : 0;
  const chart = graded.slice(0, 10).reverse().map((s) => ({ name: s.activityTitle.slice(0, 14), Nota: Math.round(((s.score ?? 0) / s.maxScore) * 100) }));
  const isGrades = currentView === 'student/grades';

  return (
    <div className="p-4 lg:p-6 max-w-6xl mx-auto space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-[#111827]">{isGrades ? 'Notas' : 'Progresso'}</h1>
        <p className="text-sm text-[#6B7280]">Seus planos de estudo, atividades corrigidas e pontos.</p>
      </div>

      {!points || !history ? <StatsSkeleton /> : (
        <div className="grid grid-cols-2 lg:grid-cols-4 gap-3">
          {[
            { icon: Star, label: 'Pontos totais', value: points.totalPoints, color: '#F59E0B' },
            { icon: Award, label: 'Nota média', value: `${avg}%`, color: '#1E88E5' },
            { icon: CheckCircle2, label: 'Atividades corrigidas', value: graded.length, color: '#22C55E' },
            { icon: CalendarDays, label: 'Pontos de revisão semanal', value: points.weeklyReviewPoints, color: '#081774' },
          ].map(({ icon: Icon, label, value, color }) => (
            <div key={label} className="bg-white rounded-2xl p-4 border border-gray-100">
              <div className="w-9 h-9 rounded-xl flex items-center justify-center mb-2" style={{ background: `${color}15`, color }}><Icon className="w-5 h-5" /></div>
              <div className="text-xl font-bold text-[#111827]">{value}</div>
              <div className="text-xs text-[#6B7280]">{label}</div>
            </div>
          ))}
        </div>
      )}

      {chart.length > 0 && (
        <section className="bg-white rounded-2xl p-5 border border-gray-100">
          <h2 className="text-base font-semibold text-[#111827] mb-3">Últimas notas (%)</h2>
          <div className="h-52">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={chart}>
                <CartesianGrid strokeDasharray="3 3" stroke="#F3F4F6" vertical={false} />
                <XAxis dataKey="name" tick={{ fontSize: 10, fill: '#9CA3AF' }} axisLine={false} tickLine={false} />
                <YAxis domain={[0, 100]} tick={{ fontSize: 11, fill: '#9CA3AF' }} axisLine={false} tickLine={false} width={28} />
                <Tooltip />
                <Bar dataKey="Nota" fill="#1E88E5" radius={[6, 6, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </section>
      )}

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-4">
        <section className="bg-white rounded-2xl p-5 border border-gray-100">
          <h2 className="text-base font-semibold text-[#111827] mb-3 flex items-center gap-2"><BookOpen className="w-4 h-4 text-[#1E88E5]" /> Planos de estudo</h2>
          {assignments === null ? <ListSkeleton rows={2} /> : assignments.length === 0 ? (
            <p className="text-sm text-[#9CA3AF]">Nenhum plano atribuído.</p>
          ) : (
            <ul className="space-y-3">
              {assignments.map((a) => (
                <li key={a.id}>
                  <button onClick={() => navigate(`/student/assignment/${a.id}`)} className="w-full text-left text-sm">
                    <div className="flex justify-between gap-2 mb-1">
                      <span className="truncate font-medium text-[#111827]">{a.studyPlanTitle}</span>
                      <span className="text-xs text-[#6B7280] whitespace-nowrap">{a.percentage}% · {a.grade ?? 0} pts</span>
                    </div>
                    <div className="w-full bg-gray-100 rounded-full h-2">
                      <div className="h-2 rounded-full" style={{ width: `${a.percentage}%`, background: a.completed ? '#22C55E' : '#1E88E5' }} />
                    </div>
                  </button>
                </li>
              ))}
            </ul>
          )}
        </section>

        <section className="bg-white rounded-2xl p-5 border border-gray-100">
          <h2 className="text-base font-semibold text-[#111827] mb-3">Histórico de atividades</h2>
          {history === null ? <ListSkeleton rows={3} /> : history.length === 0 ? (
            <p className="text-sm text-[#9CA3AF]">Você ainda não entregou atividades.</p>
          ) : (
            <ul className="divide-y divide-gray-100">
              {history.map((s) => (
                <li key={s.id}>
                  <button onClick={() => navigate(`/student/activities/item/${s.activityId}`)} className="w-full text-left py-2.5 flex items-center gap-3">
                    <div className="flex-1 min-w-0">
                      <div className="text-sm font-semibold text-[#111827] truncate">{s.activityTitle}</div>
                      <div className="text-xs text-[#6B7280]">{TYPE_LABELS[s.activityType]} · {formatDate(s.submittedAt)}</div>
                    </div>
                    {s.status === 'GRADED'
                      ? <span className="text-xs font-bold text-[#16A34A]">{s.score}/{s.maxScore}</span>
                      : <span className="text-xs text-[#B45309] inline-flex items-center gap-1"><Clock className="w-3.5 h-3.5" /> Em correção</span>}
                  </button>
                </li>
              ))}
            </ul>
          )}
        </section>
      </div>
    </div>
  );
}
