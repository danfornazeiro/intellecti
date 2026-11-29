import { CheckCircle2, ChevronRight, Clock, Lock } from 'lucide-react';
import { TYPE_LABELS, formatDate, type ActivityDTO } from '../../../services/activityService';
import { TYPE_STYLE } from '../../shared/activityUi';

/** Linha de atividade com o status da entrega do aluno. */
export function ActivityRow({ activity, onOpen, showTopic = false }: { activity: ActivityDTO; onOpen: () => void; showTopic?: boolean }) {
  const style = TYPE_STYLE[activity.type];
  const Icon = style.icon;
  const sub = activity.mySubmission;

  let status;
  if (sub?.status === 'GRADED') {
    status = <span className="inline-flex items-center gap-1 text-xs font-semibold text-[#16A34A]"><CheckCircle2 className="w-4 h-4" /> {sub.score}/{sub.maxScore} pts</span>;
  } else if (sub?.status === 'SUBMITTED') {
    status = <span className="inline-flex items-center gap-1 text-xs font-semibold text-[#B45309]"><Clock className="w-4 h-4" /> Aguardando correção</span>;
  } else if (activity.locked) {
    status = <span className="inline-flex items-center gap-1 text-xs text-[#6B7280]"><Lock className="w-4 h-4" /> Abre {formatDate(activity.availableAt)}</span>;
  } else if (activity.closed) {
    status = <span className="text-xs text-[#EF4444]">Prazo encerrado</span>;
  } else {
    status = <span className="text-xs font-semibold text-[#1E88E5]">{activity.maxScore > 0 ? `Vale ${activity.maxScore} pts` : 'Pendente'}</span>;
  }

  return (
    <button onClick={onOpen} className="w-full text-left flex items-center gap-3 py-3 px-1 hover:bg-gray-50 rounded-xl transition-colors">
      <span className="w-9 h-9 rounded-xl flex items-center justify-center flex-shrink-0" style={{ background: style.bg, color: style.color }}>
        <Icon className="w-4 h-4" />
      </span>
      <div className="flex-1 min-w-0">
        <div className="text-sm font-semibold text-[#111827] truncate">{activity.title}</div>
        <div className="text-xs text-[#6B7280] truncate">
          {showTopic ? `${activity.topicTitle} · ${TYPE_LABELS[activity.type]}` : TYPE_LABELS[activity.type]}
          {activity.dueDate && ` · até ${formatDate(activity.dueDate)}`}
        </div>
      </div>
      <div className="flex-shrink-0 text-right">{status}</div>
      <ChevronRight className="w-4 h-4 text-[#9CA3AF] flex-shrink-0" />
    </button>
  );
}
