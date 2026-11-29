import { apiRequest, fetchBlobUrl } from './http';

export interface AttachmentDTO {
  id: string;
  name: string;
  contentType: string;
  size: number;
  uploadedAt: string;
  downloadUrl: string;
}

export const ACCEPTED_FILE_TYPES =
  '.pdf,.txt,.csv,.doc,.docx,.ppt,.pptx,.xls,.xlsx,.odt,.png,.jpg,.jpeg,.gif,.webp,.heic,.mp3,.wav,.m4a,.ogg,.mp4,.webm,.mov';

export const MAX_FILE_SIZE_MB = 10;

/** Envia um arquivo (campo "file") para a rota informada, ex.: /lessons/content/{id}/files */
export function uploadFile(path: string, file: File): Promise<AttachmentDTO> {
  const formData = new FormData();
  formData.append('file', file);
  return apiRequest<AttachmentDTO>(path, {
    method: 'POST',
    formData,
    errorMessage: 'Não foi possível enviar o arquivo.',
  });
}

/** Abre o anexo em nova aba (PDF, imagem, áudio, vídeo) ou baixa, enviando o token. */
export async function openAttachment(attachment: AttachmentDTO, forceDownload = false): Promise<void> {
  const url = await fetchBlobUrl(`/files/${attachment.id}${forceDownload ? '?download=true' : ''}`);
  const link = document.createElement('a');
  link.href = url;
  if (forceDownload) {
    link.download = attachment.name;
  } else {
    link.target = '_blank';
    link.rel = 'noopener';
  }
  document.body.appendChild(link);
  link.click();
  link.remove();
  setTimeout(() => URL.revokeObjectURL(url), 60_000);
}

export async function deleteAttachment(fileId: string): Promise<void> {
  await apiRequest(`/files/${fileId}`, { method: 'DELETE', errorMessage: 'Não foi possível remover o arquivo.' });
}

export function formatFileSize(bytes: number): string {
  if (bytes < 1024) return `${bytes} B`;
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(0)} KB`;
  return `${(bytes / (1024 * 1024)).toFixed(1)} MB`;
}
