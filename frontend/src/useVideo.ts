import { useEffect, useState } from 'react';
import axios, { AxiosError } from 'axios';
import { getEnv } from './utils/Env';
import { toSafeId } from './utils/safeId';
import type { VideoSummary } from './useAllVideos';
import i18n from './i18n';

type LoadingState = 'loading' | 'success' | 'error';

export function useVideo(id: string) {
  const [value, setValue] = useState<VideoSummary | null>(null);
  const [loading, setLoading] = useState<LoadingState>('loading');
  const [message, setMessage] = useState('Loading...');

  useEffect(() => {
    const safeId = toSafeId(id);
    if (!safeId) {
      setLoading('error');
      setMessage(i18n.t('video.notFound'));
      return;
    }
    const getVideo = async () => {
      try {
        const response = await axios.get<VideoSummary>(`${getEnv().API_BASE_URL}/videos/${safeId}`);
        setValue(response.data);
        setLoading('success');
      } catch (error: unknown) {
        setLoading('error');
        setMessage(
          (error as AxiosError).response?.status === 404 ? i18n.t('video.notFound') : i18n.t('video.fetchError')
        );
      }
    };
    void getVideo();
  }, [id]);

  return { value, loading, message };
}
