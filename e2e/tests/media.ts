/**
 * Minimal media files that pass the backend content validation (MP4 `ftyp` box and PNG
 * signature) without committing binary fixtures.
 */
const ONE_PIXEL_PNG =
  'iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg==';

function box(type: string, payload: Buffer): Buffer {
  const header = Buffer.alloc(8);
  header.writeUInt32BE(8 + payload.length, 0);
  header.write(type, 4, 'ascii');
  return Buffer.concat([header, payload]);
}

export function pngThumbnail(name: string) {
  return { name, mimeType: 'image/png', buffer: Buffer.from(ONE_PIXEL_PNG, 'base64') };
}

export function mp4Video(name: string, seconds = 3) {
  const ftyp = box('ftyp', Buffer.from('isom\0\0\0\0isomiso2', 'ascii'));
  const movieHeader = Buffer.alloc(20);
  movieHeader.writeUInt32BE(1000, 12);
  movieHeader.writeUInt32BE(seconds * 1000, 16);
  const moov = box('moov', box('mvhd', movieHeader));
  return { name, mimeType: 'video/mp4', buffer: Buffer.concat([ftyp, moov]) };
}
