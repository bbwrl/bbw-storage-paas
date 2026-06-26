import { useEffect, useState } from 'react'
import { loadImage, deleteFile } from './storageService'

// Laedt ein einzelnes Bild als Blob-URL, damit der Auth-Header mitgeht.
export default function Thumbnail({ apiKey, album, filename, onDelete }) {
  const [src, setSrc] = useState(null)
  const [error, setError] = useState(false)
  const [deleting, setDeleting] = useState(false)

  useEffect(() => {
    let objectUrl
    let active = true
    loadImage(apiKey, album, filename)
      .then((url) => {
        if (active) {
          objectUrl = url
          setSrc(url)
        }
      })
      .catch(() => active && setError(true))
    return () => {
      active = false
      if (objectUrl) URL.revokeObjectURL(objectUrl)
    }
  }, [apiKey, album, filename])

  async function handleDelete() {
    if (!confirm(`Möchtest du "${filename}" wirklich löschen?`)) return
    setDeleting(true)
    try {
      await deleteFile(apiKey, album, filename)
      onDelete?.()
    } catch (e) {
      alert(`Fehler beim Löschen: ${e.message}`)
      setDeleting(false)
    }
  }

  return (
    <figure className="thumb">
      {error ? (
        <div className="thumb-fallback">⚠️</div>
      ) : src ? (
        <img src={src} alt={filename} />
      ) : (
        <div className="thumb-fallback">…</div>
      )}
      <figcaption>
        <div>{filename}</div>
        <button
          onClick={handleDelete}
          disabled={deleting || !src}
          className="delete-btn"
          title="Bild löschen"
        >
          {deleting ? '…' : '🗑️'}
        </button>
      </figcaption>
    </figure>
  )
}
