/** Placeholders de carregamento (skeletons) usados enquanto os dados chegam da API. */

export function SkeletonBlock({ className = '' }: { className?: string }) {
  return <div className={`animate-pulse rounded-xl bg-gray-200/80 ${className}`} />;
}

export function CardGridSkeleton({ count = 6 }: { count?: number }) {
  return (
    <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-4" aria-busy="true" aria-label="Carregando">
      {Array.from({ length: count }).map((_, i) => (
        <div key={i} className="bg-white rounded-2xl p-5 border border-gray-100 space-y-3">
          <SkeletonBlock className="h-5 w-20" />
          <SkeletonBlock className="h-5 w-3/4" />
          <SkeletonBlock className="h-4 w-full" />
          <SkeletonBlock className="h-4 w-2/3" />
          <div className="flex gap-2 pt-2">
            <SkeletonBlock className="h-8 flex-1" />
            <SkeletonBlock className="h-8 flex-1" />
          </div>
        </div>
      ))}
    </div>
  );
}

export function ListSkeleton({ rows = 4 }: { rows?: number }) {
  return (
    <div className="space-y-3" aria-busy="true" aria-label="Carregando">
      {Array.from({ length: rows }).map((_, i) => (
        <div key={i} className="bg-white rounded-2xl p-5 border border-gray-100 flex items-center gap-4">
          <SkeletonBlock className="w-10 h-10 flex-shrink-0" />
          <div className="flex-1 space-y-2">
            <SkeletonBlock className="h-4 w-1/3" />
            <SkeletonBlock className="h-3 w-2/3" />
            <SkeletonBlock className="h-2 w-full" />
          </div>
        </div>
      ))}
    </div>
  );
}

export function DetailSkeleton() {
  return (
    <div className="space-y-4" aria-busy="true" aria-label="Carregando">
      <div className="bg-white rounded-2xl p-6 border border-gray-100 space-y-3">
        <SkeletonBlock className="h-4 w-28" />
        <SkeletonBlock className="h-7 w-1/2" />
        <SkeletonBlock className="h-4 w-3/4" />
      </div>
      <div className="grid gap-4 lg:grid-cols-[280px_minmax(0,1fr)]">
        <SkeletonBlock className="h-64" />
        <div className="space-y-3">
          <SkeletonBlock className="h-40" />
          <SkeletonBlock className="h-40" />
        </div>
      </div>
    </div>
  );
}

export function StatsSkeleton({ count = 4 }: { count?: number }) {
  return (
    <div className="grid grid-cols-2 lg:grid-cols-4 gap-4" aria-busy="true">
      {Array.from({ length: count }).map((_, i) => (
        <div key={i} className="bg-white rounded-2xl p-5 border border-gray-100 space-y-3">
          <SkeletonBlock className="h-9 w-9" />
          <SkeletonBlock className="h-6 w-16" />
          <SkeletonBlock className="h-3 w-24" />
        </div>
      ))}
    </div>
  );
}
