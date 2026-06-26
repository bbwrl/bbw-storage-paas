import { useState } from 'react'
import { listFiles, groupByAlbum } from './storageService'
import Thumbnail from './Thumbnail'
import FileUpload from './FileUpload'
import bbwLogo from '../logo-bbw.svg'

const DEFAULT_KEY = 'learner-alice-key-123'

export default function App() {
  const [apiKey, setApiKey] = useState(DEFAULT_KEY)
  const [albums, setAlbums] = useState([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState(null)
  const [loaded, setLoaded] = useState(false)

  async function load() {
    setLoading(true)
    setError(null)
    try {
      const files = await listFiles(apiKey)
      const grouped = groupByAlbum(files)
      setAlbums([...grouped.entries()].map(([name, items]) => ({ name, items })))
      setLoaded(true)
    } catch (e) {
      setError(e.message)
      setAlbums([])
    } finally {
      setLoading(false)
    }
  }

  return (
    <main className="container">
      <div className="header">
        <img src={bbwLogo} alt="BBW Logo" className="header-logo" />
        <h1>Storage-PaaS</h1>
      </div>

      <div className="toolbar">
        <div className="key-input-group">
          <input
            type="text"
            value={apiKey}
            onChange={(e) => {
              setApiKey(e.target.value)
              setAlbums([])
            }}
            placeholder="API-Key"
            spellCheck={false}
          />

          <div className="key-examples">
            <span>learner-alice-key-123</span>
            <span>learner-bob-key-456</span>
            <span>learner-charlie-key-789</span>
          </div>
        </div>
        <button onClick={load} disabled={loading || !apiKey}>
          {loading ? 'Lade…' : 'Alben laden'}
        </button>
      </div>


      <FileUpload apiKey={apiKey} onUploadSuccess={load} />

      {error && <p className="error">Fehler: {error}</p>}

      {loaded && !error && albums.length === 0 && (
        <p className="empty">Keine Dateien für diesen API-Key.</p>
      )}

      {albums.map((album) => (
        <section key={album.name} className="album">
          <h2>
            {album.name} <span className="count">({album.items.length})</span>
          </h2>
          <div className="grid">
            {album.items.map((file) => (
              <Thumbnail
                key={file.filename}
                apiKey={apiKey}
                album={album.name}
                filename={file.filename}
                onDelete={load}
              />
            ))}
          </div>
        </section>
      ))}

      <footer className="docs-footer">
        <span className="docs-label">API-Dokumentation:</span>
        <a href="http://localhost:8080/swagger-ui.html" target="_blank" rel="noopener noreferrer">Swagger UI</a>
        <span className="separator">•</span>
        <a href="http://localhost:8080/api-docs" target="_blank" rel="noopener noreferrer">OpenAPI Docs</a>
      </footer>
    </main>
  )
}
