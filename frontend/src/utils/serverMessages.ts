import i18n from '../i18n';

/**
 * The REST API answers with English messages. They are mapped to translation keys here so the
 * interface never mixes languages; unknown messages are shown unchanged.
 */
const SERVER_MESSAGE_KEYS: Record<string, string> = {
  'Invalid email or password': 'server.invalidCredentials',
  'Email is already registered': 'server.emailTaken',
  'Username is already taken': 'server.usernameTaken',
  'Enter a valid email address.': 'auth.validEmail',
  'Enter your email address.': 'server.enterEmail',
  'Enter your password.': 'auth.requiredPassword',
  'Use 3-50 letters, numbers or underscores.': 'auth.usernameRules',
  'Password must contain 8-72 characters.': 'server.passwordLength',
  'Password cannot contain only spaces.': 'server.passwordBlank',
  'A local account already uses this email. Sign in with your password; Google was not linked.':
    'server.googleLocalAccount',
  'Google sign-in failed.': 'server.googleFailed',
  'Authentication required': 'server.authRequired',
  'Authentication required.': 'server.authRequired',
  'Authentication is required.': 'server.authRequired',
  'Log in to manage subscriptions.': 'server.loginSubscribe',
  'Log in to view your subscriptions.': 'server.loginSubscribe',
  'Log in to manage favorite videos.': 'server.loginFavorites',
  'Log in to view favorite videos.': 'server.loginFavorites',
  'Log in to rate videos.': 'server.loginRate',
  'Log in to comment.': 'server.loginComment',
  'Log in to like comments.': 'server.loginComment',
  'Log in to upload videos.': 'server.loginUpload',
  'Log in to edit videos.': 'server.loginEdit',
  'Users cannot subscribe to themselves.': 'server.selfSubscription',
  'Rating must be between 1 and 5.': 'server.ratingRange',
  'Comment cannot be empty.': 'server.commentEmpty',
  'Comment must be at most 2000 characters.': 'server.commentTooLong',
  'Title is required and must contain at most 255 characters.': 'server.titleRequired',
  'Description is required.': 'server.descriptionRequired',
  'A video file is required.': 'server.videoRequired',
  'An image thumbnail is required.': 'server.thumbnailRequired',
  'Video files must not exceed 100 MB.': 'server.videoTooLarge',
  'Only MP4 video files are supported.': 'server.mp4Only',
  'The video file is not a valid MP4.': 'server.invalidMp4',
  'Only JPEG, PNG, WebP or GIF thumbnails are supported.': 'server.imageOnly',
  'The thumbnail is not a valid JPEG, PNG, WebP or GIF image.': 'server.invalidImage',
  'The video could not be published.': 'server.publishFailed',
  'You cannot edit this video.': 'server.editForbidden',
  'Video not found.': 'server.videoNotFound',
  'Display name must be at most 50 characters.': 'server.displayNameLength',
  'Description must be at most 2000 characters.': 'server.descriptionLength',
  'Website must be at most 500 characters.': 'server.websiteLength',
  'Website must be an http or https URL.': 'server.websiteUrl',
  'Avatar URL must be an http or https URL.': 'server.avatarUrl',
  'Location must be at most 200 characters.': 'server.locationLength',
  'Category must contain at most 80 characters.': 'server.categoryLength',
};

export function translateServerMessage(message: string | undefined | null, fallback = ''): string {
  if (!message) return fallback;
  const key = SERVER_MESSAGE_KEYS[message];
  return key ? i18n.t(key) : message;
}
