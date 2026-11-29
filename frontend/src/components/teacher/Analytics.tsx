import { AlertTriangle, Award, ClipboardCheck, TrendingUp, Users } from 'lucide-react';
import { Area, AreaChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import type { NavigationProps } from '../../App';
import { formatDate } from '../../services/activityService';
import { SkeletonBlock, StatsSkeleton } from '../shared/Skeletons';
import { StatCard, useTeacherOverview } from './TeacherDashboard';

export function Analytics(_props: NavigationProps) {
  const data = useTeacherOverview();
  const chart = data?.weeklySubmissions.map((w) => ({ week: formatDate(w.weekStart), Entregas: w.submissions })) ?? [];
  const engagement = data && data.totalStudents > 0 ? Math.round((data.studentsActiveThisWeek / data.totalStudents) * 100) : 0;

  return (
    <div className="p-4 lg:p-6 max-w-7xl mx-auto space-y-6">
      <div>
        <h1 className="text-2xl" style={{ fontWeight: 700, color: '#111827' }}>Analytics</h1>
        <p className="text-sm text-[#6B7280]">Desempenho e engajamento dos alunos (dados reais da plataforma).</p>
      </div>

      {!data ? <StatsSkeleton /> : (
        <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
          <StatCard icon={TrendingUp} label="Conclusão média das atribuições" value={`${data.avgAssignmentCompletion}%`} color="#22C55E" bg="#F0FDF4" />
          <StatCard icon={Award} label="Nota média nas atividades" value={`${data.avgActivityScore}%`} color="#1E88E5" bg="#EFF6FF" />
          <StatCard icon={Users} label="Engajamento na semana" value={`${engagement}%`} hint={`${data.studentsActiveThisWeek} de ${data.totalStudents} alunos`} color="#F59E0B" bg="#FFFBEB" />
          <StatCard icon={ClipboardCheck} label="Atividades publicadas" value={data.publishedActivities} hint={`${data.activities} no total`} color="#8B5CF6" bg="#F5F3FF" />
        </div>
      )}

      <section className="bg-white rounded-2xl p-5 border border-gray-50 shadow-[0_2px_16px_rgba(0,0,0,0.06)]">
        <h2 className="text-base font-semibold text-[#111827]">Entregas por semana</h2>
        <p className="text-xs text-[#6B7280] mb-3">Últimas 8 semanas</p>
        {!data ? <SkeletonBlock className="h-56" /> : (
          <div className="h-56">
            <ResponsiveContainer width="100%" height="100%">
              <AreaChart data={chart}>
                <defs>
                  <linearGradient id="entregas" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#1E88E5" stopOpacity={0.25} />
                    <stop offset="95%" stopColor="#1E88E5" stopOpacity={0} />
                  </linearGradient>
                </defs>
                <CartesianGrid strokeDasharray="3 3" stroke="#F3F4F6" vertical={false} />
                <XAxis dataKey="week" tick={{ fontSize: 11, fill: '#9CA3AF' }} axisLine={false} tickLine={false} />
                <YAxis allowDecimals={false} tick={{ fontSize: 11, fill: '#9CA3AF' }} axisLine={false} tickLine={false} width={28} />
                <Tooltip />
                <Area type="monotone" dataKey="Entregas" stroke="#1E88E5" strokeWidth={2} fill="url(#entregas)" />
              </AreaChart>
            </ResponsiveContainer>
          </div>
        )}
      </section>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-4">
        <section className="bg-white rounded-2xl p-5 border border-gray-50 shadow-[0_2px_16px_rgba(0,0,0,0.06)]">
          <h2 className="text-base font-semibold text-[#111827] flex items-center gap-2"><AlertTriangle className="w-4 h-4 text-[#EF4444]" /> Atividades mais difíceis</h2>
          <p className="text-xs text-[#6B7280] mb-3">Menor nota média primeiro</p>
          {!data ? <div className="space-y-2">{[0, 1, 2].map((i) => <SkeletonBlock key={i} className="h-10" />)}</div>
            : data.hardestActivities.length === 0 ? <p className="text-sm text-[#9CA3AF]">Ainda não há atividades corrigidas.</p> : (
              <ul className="space-y-3">
                {data.hardestActivities.map((a, i) => (
                  <li key={a.id} className="text-sm">
                    <div className="flex justify-between gap-2 mb-1">
                      <span className="truncate"><strong>{i + 1}.</strong> {a.title} <span className="text-xs text-[#9CA3AF]">· {a.topic}</span></span>
                      <span className="font-semibold" style={{ color: a.avgPercentage < 60 ? '#EF4444' : a.avgPercentage < 80 ? '#F59E0B' : '#16A34A' }}>{a.avgPercentage}%</span>
                    </div>
                    <div className="w-full bg-gray-100 rounded-full h-2">
                      <div className="h-2 rounded-full" style={{ width: `${a.avgPercentage}%`, background: a.avgPercentage < 60 ? '#EF4444' : a.avgPercentage < 80 ? '#F59E0B' : '#22C55E' }} />
                    </div>
                    <div className="text-xs text-[#9CA3AF] mt-0.5">{a.attempts} entrega(s)</div>
                  </li>
                ))}
              </ul>
            )}
        </section>

        <section className="bg-white rounded-2xl p-5 border border-gray-50 shadow-[0_2px_16px_rgba(0,0,0,0.06)]">
          <h2 className="text-base font-semibold text-[#111827]">Progresso por atribuição</h2>
          <p className="text-xs text-[#6B7280] mb-3">Média de conclusão dos alunos</p>
          {!data ? <div className="space-y-2">{[0, 1, 2].map((i) => <SkeletonBlock key={i} className="h-10" />)}</div>
            : data.assignmentProgress.length === 0 ? <p className="text-sm text-[#9CA3AF]">Nenhuma atribuição ainda.</p> : (
              <ul className="space-y-3">
                {data.assignmentProgress.map((a) => (
                  <li key={a.id} className="text-sm">
                    <div className="flex justify-between gap-2 mb-1">
                      <span className="truncate text-[#111827]">{a.title}</span>
                      <span className="text-xs text-[#6B7280] whitespace-nowrap">{a.avgPercentage}% · {a.completed}/{a.students}</span>
                    </div>
                    <div className="w-full bg-gray-100 rounded-full h-2">
                      <div className="h-2 rounded-full bg-[#22C55E]" style={{ width: `${a.avgPercentage}%` }} />
                    </div>
                  </li>
                ))}
              </ul>
            )}
        </section>
      </div>
    </div>
  );
}
