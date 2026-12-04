import { useAgora } from '../api'
import { fmtData, fmtDuracao, fmtHora } from '../formato'

export function Topo({ turno, erroTurno, online, modo, onModo, onVisaoGeral }) {
  const agora = useAgora()
  const restante = turno ? (new Date(turno.fimPrevisto).getTime() - agora) / 1000 : null

  return (
    <header className="topo painel">
      <div className="marca">
        <span className="logo" aria-hidden="true">VDF</span>
        <div>
          <strong>Virtual Data Factory</strong>
          <small>Linha de montagem de motores</small>
        </div>
      </div>

      <div className="turno-info">
        {turno ? (
          <>
            <span className="chip chip-amarelo">Turno {turno.turno}</span>
            <span>{fmtData(turno.data)} · {fmtHora(turno.inicio)}–{fmtHora(turno.fimPrevisto)}</span>
            <span className="texto-3">
              {restante > 0 ? `termina em ${fmtDuracao(restante)}` : 'horário do turno encerrado'}
            </span>
          </>
        ) : (
          <span className="texto-3">{erroTurno || 'Carregando turno…'}</span>
        )}
      </div>

      <div className="topo-acoes">
        <div className="alternador" role="group" aria-label="Modo de navegação">
          <button type="button" className={modo === 'aerea' ? 'ativo' : ''} onClick={() => onModo('aerea')}>Vista aérea</button>
          <button type="button" className={modo === 'caminhar' ? 'ativo' : ''} onClick={() => onModo('caminhar')}>Caminhar</button>
        </div>
        <button type="button" className="botao-sec" onClick={onVisaoGeral}>Visão geral</button>
        <span className={`status-api ${online ? 'bom' : 'critico'}`}>
          <i aria-hidden="true">{online ? '●' : '✕'}</i> {online ? 'API conectada' : 'API fora do ar'}
        </span>
        <time className="relogio">{new Date(agora).toLocaleTimeString('pt-BR')}</time>
      </div>
    </header>
  )
}
