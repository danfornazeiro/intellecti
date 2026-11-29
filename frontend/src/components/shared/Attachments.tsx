import { useRef, useState } from 'react';
import { Download, File, FileImage, FileText, Film, Loader2, Music, Paperclip, Trash2, Upload } from 'lucide-react';
import { toast } from 'sonner';
import {
  ACCEPTED_FILE_TYPES, MAX_FILE_SIZE_MB, deleteAttachment, formatFileSize, openAttachment, uploadFile,
  type AttachmentDTO,
} from '../../services/fileService';

function iconFor(contentType: string) {
  if (contentType.startsWith('image/')) return FileImage;
  if (contentType.startsWith('audio/')) return Music;
  if (contentType.startsWith('video/')) return Film;
  if (contentType === 'application/pdf' || contentType.startsWith('text/')) return FileText;
  return File;
}

interface AttachmentListProps {
  attachments: AttachmentDTO[];
  canDelete?: boolean;
  onDeleted?: (id: string) => void;
}

export function AttachmentList({ attachments, canDelete = false, onDeleted }: AttachmentListProps) {
  const [busyId, setBusyId] = useState<string | null>(null);

  if (attachments.length === 0) return null;

  const handle = async (id: string, action: () => Promise<void>) => {
    setBusyId(id);
    try {
      await action();
    } catch (error) {
      toast.error(error instanceof Error ? error.message : 'Erro ao acessar o arquivo.');
    } finally {
      setBusyId(null);
    }
  };

  return (
    <ul className="space-y-1.5">
      {attachments.map((attachment) => {
        const Icon = iconFor(attachment.contentType);
        const busy = busyId === attachment.id;
        return (
          <li key={attachment.id} className="flex items-center gap-2 bg-white border border-gray-100 rounded-xl px-3 py-2">
            <Icon className="w-4 h-4 text-[#1E88E5] flex-shrink-0" />
            <button
              type="button"
              onClick={() => handle(attachment.id, () => openAttachment(attachment))}
              className="flex-1 min-w-0 text-left text-sm text-[#111827] hover:text-[#1E88E5] truncate"
              title="Abrir"
            >
              {attachment.name}
            </button>
            <span className="text-xs text-[#9CA3AF] flex-shrink-0">{formatFileSize(attachment.size)}</span>
            {busy ? (
              <Loader2 className="w-4 h-4 animate-spin text-[#6B7280]" />
            ) : (
              <>
                <button type="button" title="Baixar" className="text-[#6B7280] hover:text-[#1E88E5]"
                        onClick={() => handle(attachment.id, () => openAttachment(attachment, true))}>
                  <Download className="w-4 h-4" />
                </button>
                {canDelete && (
                  <button type="button" title="Remover" className="text-[#9CA3AF] hover:text-[#EF4444]"
                          onClick={() => handle(attachment.id, async () => {
                            if (!confirm(`Remover "${attachment.name}"?`)) return;
                            await deleteAttachment(attachment.id);
                            onDeleted?.(attachment.id);
                            toast.success('Arquivo removido.');
                          })}>
                    <Trash2 className="w-4 h-4" />
                  </button>
                )}
              </>
            )}
          </li>
        );
      })}
    </ul>
  );
}

interface FileUploadButtonProps {
  /** Rota de upload, ex.: /lessons/content/{id}/files */
  uploadPath: string;
  onUploaded: (attachment: AttachmentDTO) => void;
  label?: string;
  disabled?: boolean;
}

export function FileUploadButton({ uploadPath, onUploaded, label = 'Anexar arquivo', disabled }: FileUploadButtonProps) {
  const inputRef = useRef<HTMLInputElement>(null);
  const [uploading, setUploading] = useState(false);

  const handleFiles = async (files: FileList | null) => {
    if (!files || files.length === 0) return;
    setUploading(true);
    try {
      for (const file of Array.from(files)) {
        if (file.size > MAX_FILE_SIZE_MB * 1024 * 1024) {
          toast.error(`"${file.name}" é maior que ${MAX_FILE_SIZE_MB} MB.`);
          continue;
        }
        onUploaded(await uploadFile(uploadPath, file));
        toast.success(`"${file.name}" enviado.`);
      }
    } catch (error) {
      toast.error(error instanceof Error ? error.message : 'Erro ao enviar arquivo.');
    } finally {
      setUploading(false);
      if (inputRef.current) inputRef.current.value = '';
    }
  };

  return (
    <>
      <input ref={inputRef} type="file" multiple accept={ACCEPTED_FILE_TYPES} className="hidden"
             onChange={(e) => void handleFiles(e.target.files)} />
      <button
        type="button"
        disabled={disabled || uploading}
        onClick={() => inputRef.current?.click()}
        className="inline-flex items-center gap-1.5 px-3 py-2 rounded-xl text-xs border border-gray-200 bg-white text-[#374151] hover:border-[#1E88E5] hover:text-[#1E88E5] disabled:opacity-50"
      >
        {uploading ? <Loader2 className="w-3.5 h-3.5 animate-spin" /> : <Upload className="w-3.5 h-3.5" />}
        {uploading ? 'Enviando...' : label}
      </button>
    </>
  );
}

export function AttachmentsHeader({ count }: { count: number }) {
  return (
    <div className="flex items-center gap-1.5 text-xs font-semibold text-[#6B7280]">
      <Paperclip className="w-3.5 h-3.5" /> Anexos {count > 0 && `(${count})`}
    </div>
  );
}
