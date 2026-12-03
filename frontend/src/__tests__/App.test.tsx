import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import App from '../App';
import { useAllVideos } from '../useAllVideos';
import { useVideo } from '../useVideo';
import axios from 'axios';

jest.mock('../useAllVideos');
jest.mock('../useVideo');
jest.mock('../components/LoginForm', () => ({
  __esModule: true,
  default: ({ onLoggedIn }: { onLoggedIn: (user: { username: string; email: string }) => void }) => (
    <button onClick={() => onLoggedIn({ username: 'player_1', email: 'user@example.com' })}>Fake login</button>
  ),
}));
jest.mock('axios');

const mockedUseAllVideos = useAllVideos as jest.MockedFunction<typeof useAllVideos>;
const mockedUseVideo = useVideo as jest.MockedFunction<typeof useVideo>;
const mockedAxios = axios as jest.Mocked<typeof axios>;

describe('App routes', () => {
  beforeEach(() => {
    window.location.hash = '';
    mockedAxios.get.mockReset().mockRejectedValue(new Error('not authenticated'));
    mockedAxios.post.mockReset().mockResolvedValue({ data: {} });
    mockedUseAllVideos.mockReturnValue({
      loading: 'success',
      message: '',
      value: [],
      hasNext: false,
      loadMore: jest.fn(),
      refresh: jest.fn(),
      query: '',
      search: jest.fn(),
    });
    mockedUseVideo.mockReturnValue({ loading: 'loading', message: '', value: null });
  });

  it('starts with the light theme so its accessible color palette is applied immediately', () => {
    render(<App />);

    expect(document.querySelector('.App')).toHaveClass('light-mode');
  });

  it('opens registration from the hash route', () => {
    window.location.hash = '#register';
    render(<App />);
    expect(screen.getByRole('heading', { name: 'Create your account' })).toBeInTheDocument();
  });

  it('shows the registered user confirmation', async () => {
    mockedAxios.post.mockResolvedValue({
      data: { email: 'user@example.com', username: 'player_1' },
    });
    window.location.hash = '#register';
    render(<App />);

    fireEvent.change(screen.getByLabelText('Email address'), { target: { value: 'user@example.com' } });
    fireEvent.change(screen.getByLabelText('Username'), { target: { value: 'player_1' } });
    fireEvent.change(screen.getByLabelText('Password'), { target: { value: 'secret123' } });
    fireEvent.click(screen.getByRole('button', { name: 'Create my account' }));

    expect(await screen.findByText('Welcome, player_1!')).toBeInTheDocument();
  });

  it('shows catalog loading and error states', () => {
    mockedUseAllVideos.mockReturnValueOnce({
      loading: 'loading',
      message: '',
      value: [],
      hasNext: false,
      loadMore: jest.fn(),
      refresh: jest.fn(),
      query: '',
      search: jest.fn(),
    });
    const { rerender } = render(<App />);
    expect(screen.getByText('Loading...')).toBeInTheDocument();

    mockedUseAllVideos.mockReturnValue({
      loading: 'error',
      message: 'network error',
      value: [],
      hasNext: false,
      loadMore: jest.fn(),
      refresh: jest.fn(),
      query: '',
      search: jest.fn(),
    });
    rerender(<App />);
    expect(screen.getByText('network error')).toBeInTheDocument();
  });

  it('shows the idle catalog state', () => {
    mockedUseAllVideos.mockReturnValue({
      loading: 'idle',
      message: '',
      value: [],
      hasNext: false,
      loadMore: jest.fn(),
    });
    render(<App />);

    expect(screen.getByText('Idle...')).toBeInTheDocument();
  });

  it('offers another catalog page when more videos are available', () => {
    const loadMore = jest.fn();
    mockedUseAllVideos.mockReturnValue({
      loading: 'success',
      message: '',
      value: [],
      hasNext: true,
      loadMore,
      refresh: jest.fn(),
      query: '',
      search: jest.fn(),
    });
    render(<App />);

    fireEvent.click(screen.getByRole('button', { name: 'Load more videos' }));
    expect(loadMore).toHaveBeenCalled();
  });

  it('submits and clears a video search', () => {
    const search = jest.fn();
    mockedUseAllVideos.mockReturnValue({
      loading: 'success',
      message: '',
      value: [],
      hasNext: false,
      loadMore: jest.fn(),
      refresh: jest.fn(),
      query: 'travel',
      search,
    });

    render(<App />);

    fireEvent.change(screen.getByLabelText('Search videos'), { target: { value: '  travel  ' } });
    fireEvent.submit(screen.getByRole('button', { name: 'Search' }).closest('form')!);
    expect(search).toHaveBeenCalledWith('  travel  ');
    fireEvent.click(screen.getByRole('button', { name: 'Clear' }));
    expect(search).toHaveBeenCalledWith('');
    expect(screen.getByRole('status')).toHaveTextContent('No videos found.');
  });

  it('renders matching video cards in the normal catalog', () => {
    mockedUseAllVideos.mockReturnValue({
      loading: 'success',
      message: '',
      value: [
        {
          id: '1',
          title: 'Travel',
          description: 'A guide',
          duration: 10,
          thumbnailUrl: '/thumb',
          videoUrl: '/video',
        },
      ],
      hasNext: false,
      loadMore: jest.fn(),
      refresh: jest.fn(),
      query: '',
      search: jest.fn(),
    });
    render(<App />);

    expect(screen.getByRole('heading', { name: 'Travel' })).toBeInTheDocument();
  });

  it('returns to the catalog home page from the logo', async () => {
    window.location.hash = '#upload';
    render(<App />);
    expect(screen.getByRole('button', { name: 'Fake login' })).toBeInTheDocument();

    const logoLink = screen.getByRole('link', { name: 'ProTube home' });
    expect(logoLink).toHaveAttribute('href', '#');
    fireEvent.click(logoLink);

    expect(await screen.findByRole('heading', { name: 'Available videos' })).toBeInTheDocument();
  });

  it('redirects unauthenticated upload access to login', () => {
    window.location.hash = '#upload';
    render(<App />);

    expect(screen.getByRole('button', { name: 'Fake login' })).toBeInTheDocument();
  });

  it('asks for login before showing the own profile and limits search length', async () => {
    mockedAxios.get.mockImplementation((url) =>
      String(url).includes('/auth/me')
        ? Promise.reject(new Error('not authenticated'))
        : Promise.resolve({
            data: {
              userId: '1',
              username: 'player_1',
              displayName: 'Player One',
              description: null,
              avatarPath: null,
              website: null,
              location: null,
              publicProfile: true,
            },
          })
    );
    render(<App />);
    expect(screen.getByLabelText('Search videos')).toHaveAttribute('maxLength', '100');

    window.location.hash = '#profile';
    window.dispatchEvent(new HashChangeEvent('hashchange'));
    fireEvent.click(await screen.findByRole('button', { name: 'Fake login' }));

    expect(await screen.findByDisplayValue('Player One')).toBeInTheDocument();
  });

  it('shows the upload form after authenticating from the upload route', async () => {
    window.location.hash = '#upload';
    render(<App />);

    fireEvent.click(screen.getByRole('button', { name: 'Fake login' }));
    expect(await screen.findByRole('heading', { name: 'Upload a video' })).toBeInTheDocument();
  });

  it('shows analytics after authenticating from the analytics route', async () => {
    mockedAxios.get.mockResolvedValue({ data: [] });
    window.location.hash = '#analytics';
    render(<App />);

    fireEvent.click(screen.getByRole('button', { name: 'Fake login' }));
    expect(await screen.findByRole('heading', { name: 'Video analytics' })).toBeInTheDocument();
    expect(await screen.findByText('You have not uploaded any videos yet.')).toBeInTheDocument();
    fireEvent.click(screen.getByRole('button', { name: /Back to videos/ }));
  });

  it('shows favorites after authenticating from the favorites route', async () => {
    mockedAxios.get.mockResolvedValue({ data: [] });
    window.location.hash = '#favorites';
    render(<App />);

    fireEvent.click(screen.getByRole('button', { name: 'Fake login' }));
    expect(await screen.findByRole('heading', { name: 'Favorite videos' })).toBeInTheDocument();
    expect(await screen.findByRole('status')).toHaveTextContent('no favorite videos');
    fireEvent.click(screen.getByRole('button', { name: /Back to videos/ }));
  });

  it('shows subscriptions after authenticating from the subscriptions route', async () => {
    mockedAxios.get.mockResolvedValue({ data: [] });
    window.location.hash = '#subscriptions';
    render(<App />);

    fireEvent.click(screen.getByRole('button', { name: 'Fake login' }));
    expect(await screen.findByRole('heading', { name: 'Subscriptions' })).toBeInTheDocument();
    expect(await screen.findByRole('status')).toHaveTextContent('not subscribed');
    fireEvent.click(screen.getByRole('button', { name: /Back to videos/ }));
    expect(await screen.findByRole('heading', { name: 'Available videos' })).toBeInTheDocument();
  });

  it('opens a public profile route', () => {
    mockedAxios.get.mockResolvedValue({ data: {} });
    window.location.hash = '#profile/42';
    render(<App />);

    expect(screen.getByRole('status')).toHaveTextContent('Loading profile...');
    fireEvent.click(screen.getByRole('button', { name: 'Back to videos' }));
  });

  it('returns to the catalog after an upload succeeds', async () => {
    mockedAxios.post.mockResolvedValue({ status: 201 });
    window.location.hash = '#upload';
    render(<App />);
    fireEvent.click(screen.getByRole('button', { name: 'Fake login' }));
    fireEvent.change(await screen.findByLabelText('Title'), { target: { value: 'Video' } });
    fireEvent.change(screen.getByLabelText('Description'), { target: { value: 'Description' } });
    fireEvent.change(screen.getByLabelText('MP4 video'), {
      target: { files: [new File(['video'], 'video.mp4', { type: 'video/mp4' })] },
    });
    fireEvent.change(screen.getByLabelText('Image thumbnail'), {
      target: { files: [new File(['image'], 'thumbnail.png', { type: 'image/png' })] },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Upload video' }));

    expect(await screen.findByRole('heading', { name: 'Available videos' })).toBeInTheDocument();
  });

  it('authenticates from the login route and logs out', async () => {
    mockedAxios.post.mockResolvedValue({ data: {} });
    window.location.hash = '#login';
    render(<App />);
    fireEvent.click(screen.getByRole('button', { name: 'Fake login' }));
    window.location.hash = '';
    expect(screen.getByText('Hi, player_1')).toBeInTheDocument();

    fireEvent.click(screen.getByRole('button', { name: 'Log out' }));
    await screen.findByRole('link', { name: 'Log in' });
    expect(mockedAxios.post).toHaveBeenCalledWith(
      expect.stringContaining('/auth/logout'),
      {},
      { withCredentials: true }
    );
  });

  it('toggles dark mode from the catalog header', async () => {
    mockedAxios.put.mockResolvedValue({ data: { darkMode: true } });
    window.location.hash = '#login';
    render(<App />);
    fireEvent.click(screen.getByRole('button', { name: 'Fake login' }));
    window.location.hash = '';

    const darkModeButton = await screen.findByRole('button', { name: 'Turn on dark mode' });
    await waitFor(() => expect(darkModeButton).toBeEnabled());
    expect(darkModeButton).toHaveAttribute('aria-pressed', 'false');
    expect(darkModeButton.querySelector('svg')).toHaveAttribute('aria-hidden', 'true');
    expect(darkModeButton.textContent).toBe('');
    expect(darkModeButton.children).toHaveLength(1);
    fireEvent.click(darkModeButton);
    const lightModeButton = await screen.findByRole('button', { name: 'Turn off dark mode' });
    await waitFor(() => expect(lightModeButton).toHaveAttribute('aria-pressed', 'true'));
    expect(mockedAxios.put).toHaveBeenCalledWith(
      expect.stringContaining('/preferences/me'),
      { darkMode: true },
      { withCredentials: true }
    );
  });

  it('uses the saved display name in the catalog greeting', async () => {
    mockedAxios.get.mockResolvedValue({
      data: {
        userId: '1',
        username: 'player_1',
        displayName: 'Player One',
        description: null,
        avatarPath: 'https://example.com/avatar.png',
        website: null,
        location: null,
        publicProfile: true,
      },
    });
    mockedAxios.put.mockResolvedValue({
      data: {
        userId: '1',
        username: 'player_1',
        displayName: 'Updated Name',
        description: null,
        avatarPath: 'https://example.com/avatar.png',
        website: null,
        location: null,
        publicProfile: true,
      },
    });
    window.location.hash = '#login';
    render(<App />);
    fireEvent.click(screen.getByRole('button', { name: 'Fake login' }));
    window.location.hash = '#profile';

    expect(await screen.findByDisplayValue('Player One')).toBeInTheDocument();
    fireEvent.change(screen.getByLabelText('Display name'), { target: { value: 'Updated Name' } });
    fireEvent.click(screen.getByRole('button', { name: 'Save profile' }));
    await screen.findByText('Profile saved.');
    fireEvent.click(screen.getByRole('button', { name: 'Back to videos' }));

    await waitFor(() => expect(screen.getByText('Hi, Updated Name')).toBeInTheDocument());
    expect(screen.getByRole('img', { name: 'Profile avatar' })).toHaveAttribute(
      'src',
      'https://example.com/avatar.png'
    );
  });

  it('loads the existing avatar into the catalog greeting from the own profile', async () => {
    mockedAxios.get.mockResolvedValue({
      data: {
        userId: '1',
        username: 'player_1',
        displayName: 'Player One',
        description: null,
        avatarPath: 'https://example.com/avatar.png',
        website: null,
        location: null,
        publicProfile: true,
      },
    });
    window.location.hash = '#login';
    render(<App />);
    fireEvent.click(screen.getByRole('button', { name: 'Fake login' }));
    window.location.hash = '#profile';

    await screen.findByDisplayValue('Player One');
    fireEvent.click(screen.getByRole('button', { name: 'Back to videos' }));

    await waitFor(() => expect(screen.getByRole('img', { name: 'Profile avatar' })).toBeInTheDocument());
  });

  it('shows video detail states', () => {
    window.location.hash = '#video/1';
    const { rerender } = render(<App />);
    expect(screen.getByText('Loading video...')).toBeInTheDocument();

    mockedUseVideo.mockReturnValue({
      loading: 'error',
      message: 'missing video',
      value: null,
    });
    rerender(<App />);
    expect(screen.getByText('missing video')).toBeInTheDocument();
  });

  it('returns to catalog from a video link', () => {
    window.location.hash = '#video/1';
    mockedUseVideo.mockReturnValue({
      loading: 'success',
      message: '',
      value: {
        id: '1',
        title: 'Video',
        description: 'Description',
        duration: 2,
        thumbnailUrl: '/thumb',
        videoUrl: '/video',
      },
    });
    render(<App />);
    fireEvent.click(screen.getByRole('link', { name: /back to videos/i }));
    expect(screen.getByRole('link', { name: /back to videos/i })).toBeInTheDocument();
  });
});
