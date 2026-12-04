import { useState } from 'react'
import { fmtHora } from '../formato'

// Atalhos para os postos (alternativa ao clique na cena 3D)
export function BarraPostos({ postos, selecionado, onSelecionar }) {
  return (
    <nav className="barra-postos painel" aria-label="Postos da linha">
      {postos.map((p) => {
        const estado = p.livre ? 'livre' : p.temDefeitoEmAberto ? 'defeito' : 'ok'
        const texto = { livre: 'Livre', defeito: 'Defeito', ok: 'Ok' }[estado]
        return (
          <button key={p.idPosto} type="button" className={`atalho-posto ${selecionado === p.idPosto ? 'ativo' : ''}`}
            onClick={() => onSelecionar(p.idPosto)} title={`${p.posto} (tecla ${p.ordem})`}>
            <span className="atalho-ordem">{p.ordem}</span>
            <span className="atalho-texto">
              <strong>{p.posto}</strong>
              <small><i className={`ponto ${estado}`} aria-hidden="true" />{texto}{!p.livre && ` · ${p.numeroSerie}`}</small>
            </span>
          </button>
        )
      })}
    </nav>
  )
}

const ICONE_EVENTO = {
  entrada: { icone: '＋', classe: '' },
  movimento: { icone: '→', classe: '' },
  aprovado: { icone: '✓', classe: 'bom' },
  reprovado: { icone: '✕', classe: 'critico' },
  defeito: { icone: '⚠', classe: 'critico' },
  sanado: { icone: '✓', classe: 'bom' },
}

export function Eventos({ eventos }) {
  return (
    <section className="painel eventos" aria-live="polite">
      <h2>Acontecendo na linha</h2>
      {eventos.length ? (
        <ul>
          {eventos.slice(0, 6).map((e) => {
            const estilo = ICONE_EVENTO[e.tipo] ?? ICONE_EVENTO.movimento
            return (
              <li key={e.id}>
                <i className={estilo.classe} aria-hidden="true">{estilo.icone}</i>
                <span className="evento-texto">{e.texto}<small className="texto-3"> · {e.detalhe}</small></span>
                <time className="texto-3">{fmtHora(e.hora)}</time>
              </li>
            )
          })}
        </ul>
      ) : (
        <p className="texto-3">Aguardando movimentos da linha…</p>
      )}
    </section>
  )
}

export function Ajuda({ modo }) {
  const [aberta, setAberta] = useState(true)
  return (
    <section className={`painel ajuda ${aberta ? '' : 'fechada'}`}>
      <button type="button" className="botao-link" onClick={() => setAberta(!aberta)} aria-expanded={aberta}>
        {aberta ? 'Ocultar controles' : 'Controles'}
      </button>
      {aberta && (
        <ul>
          {modo === 'caminhar' ? (
            <li><kbd>Arrastar</kbd> olhar em volta</li>
          ) : (
            <>
              <li><kbd>Arrastar</kbd> girar</li>
              <li><kbd>Botão direito</kbd> mover</li>
              <li><kbd>Scroll</kbd> zoom</li>
            </>
          )}
          <li><kbd>W A S D</kbd> andar <kbd>Shift</kbd> correr</li>
          <li><kbd>Clique</kbd> ou <kbd>1–9</kbd> abrir posto</li>
          <li><kbd>Esc</kbd> fechar posto</li>
        </ul>
      )}
    </section>
  )
}
