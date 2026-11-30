import i18n from '../../i18n';
import { translateServerMessage } from '../serverMessages';

describe('translateServerMessage', () => {
  afterEach(async () => {
    await i18n.changeLanguage('en');
  });

  it('maps known API messages to the active language', async () => {
    expect(translateServerMessage('Invalid email or password')).toBe('Invalid email or password.');
    await i18n.changeLanguage('es');
    expect(translateServerMessage('Username is already taken')).toBe('Este nombre de usuario ya está en uso.');
    expect(document.documentElement.lang).toBe('es');
  });

  it('keeps unknown messages and falls back when there is no message', () => {
    expect(translateServerMessage('Something unexpected')).toBe('Something unexpected');
    expect(translateServerMessage(undefined, 'Fallback')).toBe('Fallback');
    expect(translateServerMessage(null)).toBe('');
  });
});
