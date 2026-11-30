import { useCallback, useEffect, useRef, useState } from 'react';
import axios from 'axios';
import { getEnv } from './utils/Env';
import i18n from './i18n';

type LoadingState = 'loading' | 'success' | 'error' | 'idle';

export type VideoSummary = {
  id: string;
  title: string;
  description: string;
  duration: number | null;
  thumbnailUrl: string;
  videoUrl: string;
  ownerId?: string | null;
  ownerUsername?: string | null;
  tags?: string[];
  category?: string;
};

export type VideoPage = {
  content: VideoSummary[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  hasNext: boolean;
};

const ALL_VIDEOS_URL = `${getEnv().API_BASE_URL}/videos`;
export function useAllVideos() {
  const [value, setValue] = useState<VideoSummary[]>([]);
  const [message, setMessage] = useState<string>('Loading...');
  const [loading, setLoading] = useState<LoadingState>('idle');
  const [hasNext, setHasNext] = useState(false);
  const [nextPage, setNextPage] = useState(0);
  const [query, setQuery] = useState('');
  const requestId = useRef(0);

  const refresh = useCallback(async (nextQuery = '') => {
    const normalizedQuery = nextQuery.trim();
    const currentRequest = ++requestId.current;
    try {
      setLoading('loading');
      const response = await axios.get<VideoPage>(ALL_VIDEOS_URL, {
        params: { page: 0, size: 12, ...(normalizedQuery ? { query: normalizedQuery } : {}) },
      });
      if (currentRequest !== requestId.current) return;
      if (response.status === 200) {
        setValue(response.data.content);
        setHasNext(response.data.hasNext);
        setNextPage(1);
      }
      setLoading('success');
    } catch {
      setLoading('error');
      if (currentRequest === requestId.current) {
        setMessage(i18n.t('errors.fetchVideos'));
      }
    }
  }, []);

  useEffect(() => {
    void refresh();
  }, [refresh]);

  const loadMore = async () => {
    if (!hasNext || loading === 'loading') return;
    try {
      setLoading('loading');
      const response = await axios.get<VideoPage>(ALL_VIDEOS_URL, {
        params: { page: nextPage, size: 12, ...(query ? { query } : {}) },
      });
      if (response.status === 200) {
        setValue((current) => [...current, ...response.data.content]);
        setHasNext(response.data.hasNext);
        setNextPage((current) => current + 1);
      }
      setLoading('success');
    } catch {
      setLoading('error');
      setMessage(i18n.t('errors.fetchMoreVideos'));
    }
  };

  const search = useCallback(
    (nextQuery: string) => {
      const normalizedQuery = nextQuery.trim();
      setQuery(normalizedQuery);
      return refresh(normalizedQuery);
    },
    [refresh]
  );

  return { value, message, loading, hasNext, loadMore, refresh, query, search };
}
