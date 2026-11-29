import { useEffect, useMemo, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { ArrowLeft, CheckCircle2, Clock, Flame, Search, Star } from 'lucide-react';
import { toast } from 'sonner';
import type { NavigationProps } from '../../App';
import { getAllStudent, type StudentResponse } from '../../services/studentService';
import {
  TYPE_LABELS, fetchStudentDetail, formatDate, teacherActivities, type PointsDTO, type StudentDetailDTO,
} from '../../services/activityService';
import { AttachmentList } from '../shared/Attachments';
import { DetailSkeleton, ListSkeleton, SkeletonBlock } from '../shared/Skeletons';
import { errorText } from '../shared/activityUi';

const avatarColors = ['#1E88E5', '#22C55E', '#8B5CF6', '#F59E0B', '#EF4444', '#F97316', '#14B8A6', '#EC4899'];

function displayName(s: { firstName?: string | null; lastName?: string | null; username?: string }) {
  return [s.firstName, s.lastName].filter(Boolean).join(' ') || s.username || 'Aluno';
}

export function Students(_props: NavigationProps) {
  const { studentId } = useParams<{ studentId: string }>();
  return studentId ? <StudentDetail studentId={studentId} /> : <StudentList />;
}

function StudentList() {
  const navigate = useNavigate();
  const [students, setStudents] = useState<StudentResponse[] | null>(null);
  const [points, setPoints] = useState<Record<string, PointsDTO>>({});
  const [query, setQuery] = useState('');

  useEffect(() => {
    getAllStudent().then(setStudents).catch((e) => { toast.error(errorText(e)); setStudents([]); });
    teacherActivities.ranking()
      .then((r) => setPoints(Object.fromEntries(r.map((p) => [p.studentId, p]))))
      .catch(() => undefined);
  }, []);

  const filtered = useMemo(() => (students ?? []).filter((s) =>
    `${displayName(s)} ${s.username} ${s.email}`.toLowerCase().includes(query.toLowerCase())), [students, query]);

  return (
    <div className="p-4 lg:p-6 max-w-7xl mx-auto space-y-5">
      <div>
        <h1 className="text-2xl font-bold text-[#111827]">Alunos</h1>
        <p className="text-sm text-[#6B7280]">{students ? `${students.length} alunos cadastrados` : 'Carregando...'}</p>
      </div>
      <div className="relative max-w-md">
        <Search className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-[#9CA3AF]" />
        <input value={query} onChange={(e) => setQuery(e.target.value)} placeholder="Buscar por nome, usuário ou e-mail..."
               className="w-full pl-9 pr-4 py-2.5 text-sm bg-white border border-gray-200 rounded-xl focus:outline-none focus:border-[#1E88E5]" />
      </div>

      {students === null ? <ListSkeleton rows={4} /> : filtered.length === 0 ? (
        <div className="bg-white rounded-2xl border border-dashed border-gray-200 p-8 text-center text-sm text-[#6B7280]">Nenhum aluno encontrado.</div>
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-3 gap-4">
          {filtered.map((s, i) => {
            const p = points[s.id];
            return (
              <button key={s.id} onClick={() => navigate(`/teacher/students/${s.id}`)}
                      className="text-left bg-white rounded-2xl p-5 border border-gray-50 shadow-[0_2px_16px_rgba(0,0,0,0.06)] hover:shadow-[0_4px_24px_rgba(0,0,0,0.1)] transition-shadow">
                <div className="flex items-center gap-3 mb-4">
                  <div className="w-11 h-11 rounded-xl flex items-center justify-center text-white font-bold" style={{ background: avatarColors[i % avatarColors.length] }}>
                    {displayName(s)[0]?.toUpperCase()}
                  </div>
                  <div className="min-w-0">
                    <div className="font-semibold text-[#111827] truncate">{displayName(s)}</div>
                    <div className="text-xs text-[#6B7280] truncate">@{s.username} · {s.email}</div>
                  </div>
                </div>
                <div className="flex items-center justify-between text-sm">
                  <span className="inline-flex items-center gap-1 text-[#EF4444]"><Flame className="w-4 h-4" /> {s.streak ?? 0}d</span>
                  <span className="inline-flex items-center gap-1 text-[#B45309] font-semibold"><Star className="w-4 h-4" /> {p?.totalPoints ?? 0} pts</span>
                  <span className="text-xs text-[#6B7280]">{p ? `${p.rank}º lugar` : ''}</span>
                </div>
                <div className="text-xs text-[#9CA3AF] mt-2">
                  {s.lastLoginDate ? `Último acesso: ${formatDate(s.lastLoginDate)}` : 'Ainda não acessou'}
                </div>
              </button>
            );
          })}
        </div>
      )}
    </div>
  );
}

function StudentDetail({ studentId }: { studentId: string }) {
  const navigate = useNavigate();
  const [detail, setDetail] = useState<StudentDetailDTO | null>(null);

  useEffect(() => {
    fetchStudentDetail(studentId).then(setDetail).catch((e) => { toast.error(errorText(e)); navigate('/teacher/students'); });
  }, [studentId, navigate]);

  if (!detail) return <div className="p-4 lg:p-6 max-w-5xl mx-auto"><DetailSkeleton /></div>;
  const { student, points, assignments, submissions } = detail;

  return (
    <div className="p-4 lg:p-6 max-w-5xl mx-auto space-y-5">
      <button onClick={() => navigate('/teacher/students')} className="inline-flex items-center gap-2 text-sm text-[#6B7280] hover:text-[#111827]">
        <ArrowLeft className="w-4 h-4" /> Voltar para alunos
      </button>

      <header className="bg-white rounded-2xl p-5 border border-gray-100">
        <h1 className="text-2xl font-bold text-[#111827]">{displayName(student)}</h1>
        <p className="text-sm text-[#6B7280]">@{student.username} · {student.email}</p>
        <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 mt-4">
          {[
            { label: 'Dias seguidos', value: `${student.streak}d` },
            { label: 'Dias de acesso', value: student.loggedDays.length },
            { label: 'Pontos', value: points?.totalPoints ?? 0 },
            { label: 'Ranking', value: points ? `${points.rank}º` : '-' },
          ].map((s) => (
            <div key={s.label} className="bg-[#F8FAFC] rounded-xl p-3">
              <div className="text-lg font-bold text-[#111827]">{s.value}</div>
              <div className="text-xs text-[#6B7280]">{s.label}</div>
            </div>
          ))}
        </div>
      </header>

      <section className="bg-white rounded-2xl p-5 border border-gray-100">
        <h2 className="text-base font-semibold text-[#111827] mb-3">Atribuições</h2>
        {assignments.length === 0 ? <p className="text-sm text-[#9CA3AF]">Nenhuma atribuição sua para este aluno.</p> : (
          <ul className="space-y-3">
            {assignments.map((a) => (
              <li key={a.assignmentStudentId} className="text-sm">
                <div className="flex justify-between gap-2 mb-1">
                  <span className="truncate font-medium">{a.studyPlanTitle}</span>
                  <span className="text-xs text-[#6B7280] whitespace-nowrap">{a.percentage}% · {a.grade ?? 0} pts · até {formatDate(a.dueDate)}</span>
                </div>
                <div className="w-full bg-gray-100 rounded-full h-2">
                  <div className="h-2 rounded-full" style={{ width: `${a.percentage}%`, background: a.completed ? '#22C55E' : '#1E88E5' }} />
                </div>
              </li>
            ))}
          </ul>
        )}
      </section>

      <section className="bg-white rounded-2xl p-5 border border-gray-100">
        <h2 className="text-base font-semibold text-[#111827] mb-3">Entregas nas suas atividades</h2>
        {submissions.length === 0 ? <p className="text-sm text-[#9CA3AF]">Nenhuma entrega ainda.</p> : (
          <ul className="divide-y divide-gray-100">
            {submissions.map((s) => (
              <li key={s.id} className="py-3 space-y-2">
                <div className="flex items-center gap-3">
                  <div className="flex-1 min-w-0">
                    <div className="text-sm font-semibold text-[#111827] truncate">{s.activityTitle}</div>
                    <div className="text-xs text-[#6B7280]">{TYPE_LABELS[s.activityType]} · {formatDate(s.submittedAt)}</div>
                  </div>
                  {s.status === 'GRADED'
                    ? <span className="text-xs font-bold text-[#16A34A] inline-flex items-center gap-1"><CheckCircle2 className="w-3.5 h-3.5" />{s.score}/{s.maxScore}</span>
                    : <span className="text-xs text-[#B45309] inline-flex items-center gap-1"><Clock className="w-3.5 h-3.5" />Aguardando correção</span>}
                </div>
                {s.answerText && <p className="text-xs text-[#374151] bg-[#F8FAFC] rounded-lg p-2 whitespace-pre-wrap">{s.answerText}</p>}
                {s.attachments.length > 0 && <AttachmentList attachments={s.attachments} />}
              </li>
            ))}
          </ul>
        )}
      </section>
      {!points && <SkeletonBlock className="h-4 w-40" />}
    </div>
  );
}
