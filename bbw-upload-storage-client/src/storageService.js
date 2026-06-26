// Service-Layer fuer die ArtStorage-API.
// Der API-Key wird bei jedem Request als Bearer-Token im Authorization-Header
// gesendet. Hinweis: Das Beispiel-Backend prueft den Key im Header "X-API-Key".
// Beide Header werden gesetzt, damit es mit beiden Varianten funktioniert.

const BASE_URL = '/api/files';

function authHeaders(apiKey) {
  return {
    Authorization: `Bearer ${apiKey}`,
    'X-API-Key': apiKey,
  };
}

async function handle(response) {
  if (!response.ok) {
    let message = `Request failed (${response.status})`;
    try {
      const body = await response.json();
      if (body?.error) message = body.error;
    } catch {
      // keine JSON-Antwort
    }
    throw new Error(message);
  }
  return response;
}

// Listet alle Dateien des API-Keys (optional nach Album gefiltert).
export async function listFiles(apiKey, album) {
  const url = album ? `${BASE_URL}?album=${encodeURIComponent(album)}` : BASE_URL;
  const res = await handle(await fetch(url, { headers: authHeaders(apiKey) }));
  return res.json(); // [{ album, filename, sizeBytes }]
}

// Baut die Download-URL fuer eine Datei (fuer <img src> via fetch -> blob).
export function fileUrl(album, filename) {
  return `${BASE_URL}/${encodeURIComponent(album)}/${encodeURIComponent(filename)}`;
}

// Laedt eine Datei als Blob-Object-URL (damit der Auth-Header mitgeschickt wird).
export async function loadImage(apiKey, album, filename) {
  const res = await handle(
    await fetch(fileUrl(album, filename), { headers: authHeaders(apiKey) })
  );
  const blob = await res.blob();
  return URL.createObjectURL(blob);
}

// Loescht eine Datei.
export async function deleteFile(apiKey, album, filename) {
  await handle(
    await fetch(fileUrl(album, filename), {
      method: 'DELETE',
      headers: authHeaders(apiKey),
    })
  );
}

// Lädt eine Datei hoch.
export async function uploadFile(apiKey, file, album) {
  const formData = new FormData();
  formData.append('file', file);
  formData.append('album', album || '(ohne Album)');

  const res = await handle(
    await fetch(BASE_URL, {
      method: 'POST',
      headers: authHeaders(apiKey),
      body: formData,
    })
  );
  return res.json();
}

// Gruppiert die flache Dateiliste nach Album.
export function groupByAlbum(files) {
  const map = new Map();
  for (const f of files) {
    const key = f.album || '(ohne Album)';
    if (!map.has(key)) map.set(key, []);
    map.get(key).push(f);
  }
  return map;
}
