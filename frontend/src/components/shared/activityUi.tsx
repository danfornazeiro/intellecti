import {
  BookOpen, ClipboardCheck, Gamepad2, GraduationCap, HelpCircle, NotebookPen, PenLine, PlayCircle,
  type LucideIcon,
} from 'lucide-react';
import type { ActivityCategory, ActivityType } from '../../services/activityService';

export const TYPE_STYLE: Record<ActivityType, { icon: LucideIcon; color: string; bg: string }> = {
  EXPLANATION: { icon: BookOpen, color: '#1E88E5', bg: '#EFF6FF' },
  VIDEO: { icon: PlayCircle, color: '#8B5CF6', bg: '#F5F3FF' },
  WRITING_EXERCISE: { icon: PenLine, color: '#0EA5E9', bg: '#F0F9FF' },
  WORDWALL_GAME: { icon: Gamepad2, color: '#F97316', bg: '#FFF7ED' },
  NOTEBOOK_EXERCISE: { icon: NotebookPen, color: '#22C55E', bg: '#F0FDF4' },
  QUIZ: { icon: HelpCircle, color: '#F59E0B', bg: '#FFFBEB' },
  KNOWLEDGE_TEST: { icon: ClipboardCheck, color: '#EF4444', bg: '#FEF2F2' },
};

export const CATEGORY_STYLE: Record<ActivityCategory, { color: string; bg: string; icon: LucideIcon }> = {
  GRAMMAR: { color: '#081774', bg: '#EEF0FB', icon: BookOpen },
  VOCABULARY: { color: '#16A34A', bg: '#F0FDF4', icon: GraduationCap },
  SKILLS: { color: '#B45309', bg: '#FFFBEB', icon: PenLine },
};

export function TypeBadge({ type, label }: { type: ActivityType; label: string }) {
  const style = TYPE_STYLE[type];
  const Icon = style.icon;
  return (
    <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-lg text-xs font-semibold"
          style={{ background: style.bg, color: style.color }}>
      <Icon className="w-3.5 h-3.5" /> {label}
    </span>
  );
}

export const inputClass =
  'w-full px-3 py-2 text-sm border border-gray-200 rounded-xl bg-white focus:outline-none focus:border-[#1E88E5] focus:ring-2 focus:ring-[#1E88E5]/10';

export function errorText(error: unknown, fallback = 'Algo deu errado.') {
  return error instanceof Error ? error.message : fallback;
}
