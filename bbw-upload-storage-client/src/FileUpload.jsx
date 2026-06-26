import { useState } from 'react'
import { uploadFile } from './storageService'

export default function FileUpload({ apiKey, onUploadSuccess }) {
  const [album, setAlbum] = useState('')
  const [uploading, setUploading] = useState(false)
  const [error, setError] = useState(null)
  const [success, setSuccess] = useState(null)

  async function handleUpload(e) {
    const file = e.target.files?.[0]
    if (!file) return

    if (!apiKey) {
      setError('API-Key ist erforderlich')
      return
    }

    setUploading(true)
    setError(null)
    setSuccess(null)

    try {
      await uploadFile(apiKey, file, album)
      setSuccess(`Datei "${file.name}" erfolgreich hochgeladen`)
      setAlbum('')
      e.target.value = ''
      onUploadSuccess?.()
    } catch (err) {
      setError(err.message)
    } finally {
      setUploading(false)
    }
  }

  return (
    <div className="upload-section">
      <h2>Datei hochladen</h2>

      <div className="upload-form">
        <div className="form-group">
          <label htmlFor="album-input">Album (optional)</label>
          <input
            id="album-input"
            type="text"
            value={album}
            onChange={(e) => setAlbum(e.target.value)}
            placeholder="z.B. Urlaub 2024"
            disabled={uploading}
          />
        </div>

        <div className="form-group">
          <label htmlFor="file-input">Datei auswählen</label>
          <input
            id="file-input"
            type="file"
            onChange={handleUpload}
            disabled={uploading || !apiKey}
            accept="image/*"
          />
        </div>
      </div>

      {uploading && <p className="info">Lädt hoch…</p>}
      {success && <p className="success">✓ {success}</p>}
      {error && <p className="error">⚠ Fehler: {error}</p>}
    </div>
  )
}
