import { useState } from 'react'
import { fmtDec, fmtMinutos, fmtNum, fmtPct } from '../formato'

// Cartão "Meta do turno": aprovados x meta, ritmo e previsão
export function PainelMeta({ turno, erro, meta, onMeta }) {
  const [editando, setEditando] = useState(false)
  const [valor, setValor] = useState(String(meta))

  if (!turno) {
    return (
      <section className="painel cartao">
        <h2>Meta do turno</h2>
        <p className="texto-3">{erro || 'Carregando…'}</p>
      </section>
    )
  }

  const aprovados = turno.aprovados
  const duracao = turno.minutosDecorridos + turno.minutosRestantes
  const esperadoAgora = duracao > 0 ? Math.round((meta * turno.minutosDecorridos) / duracao) : 0
  const faltam = Math.max(0, meta - aprovados)
  const previsao = turno.previsaoAprovadosFimTurno

  let situacao = { classe: 'atencao', icone: '⚠', texto: 'Abaixo do ritmo da meta' }
  if (aprovados >= meta) situacao = { classe: 'bom', icone: '✓', texto: 'Meta batida' }
  else if (previsao != null && previsao >= meta) situacao = { classe: 'bom', icone: '✓', texto: 'No ritmo para bater a meta' }

  const salvar = (e) => {
    e.preventDefault()
    onMeta(valor)
    setEditando(false)
  }

  return (
    <section className="painel cartao meta">
      <div className="cartao-titulo">
        <h2>Meta do turno</h2>
        {!editando && (
          <button type="button" className="botao-link" onClick={() => { setValor(String(meta)); setEditando(true) }}>
            Alterar meta
          </button>
        )}
      </div>

      {editando ? (
        <form className="form-meta" onSubmit={salvar}>
          <label htmlFor="meta">Motores aprovados por turno</label>
          <div>
            <input id="meta" type="number" min="1" value={valor} onChange={(e) => setValor(e.target.value)} autoFocus />
            <button type="submit" className="botao-pri">Salvar</button>
            <button type="button" className="botao-sec" onClick={() => setEditando(false)}>Cancelar</button>
          </div>
        </form>
      ) : (
        <>
          <div className="meta-numeros">
            <span className="meta-valor">{fmtNum(aprovados)}</span>
            <span className="texto-2">de {fmtNum(meta)} aprovados</span>
          </div>

          <div className="barra-meta" role="progressbar" aria-valuemin={0} aria-valuemax={meta} aria-valuenow={aprovados}
            aria-label={`${aprovados} de ${meta} motores aprovados`}>
            <div className="barra-meta-preenchida" style={{ width: `${Math.min(100, (aprovados / meta) * 100)}%` }} />
            <div className="barra-meta-esperado" style={{ left: `${Math.min(100, (esperadoAgora / meta) * 100)}%` }}
              title={`Esperado até agora: ${esperadoAgora}`} />
          </div>
          <div className="legenda-meta texto-3">
            <span><i className="marca-esperado" aria-hidden="true" /> esperado até agora: {fmtNum(esperadoAgora)}</span>
          </div>

          <p className={`situacao ${situacao.classe}`}>
            <i aria-hidden="true">{situacao.icone}</i> {situacao.texto}
          </p>

          <dl className="meta-detalhes">
            <div><dt>Faltam</dt><dd>{fmtNum(faltam)}</dd></div>
            <div><dt>Ritmo</dt><dd>{turno.ritmoPorHora == null ? '–' : `${fmtDec(turno.ritmoPorHora)}/h`}</dd></div>
            <div><dt>Previsão no fim</dt><dd>{fmtNum(previsao)}</dd></div>
          </dl>
        </>
      )}
    </section>
  )
}

function Bloco({ rotulo, valor, detalhe, status }) {
  return (
    <div className={`bloco ${status ? `bloco-${status.classe}` : ''}`}>
      <span className="bloco-rotulo">{rotulo}</span>
      <span className="bloco-valor">
        {status && <i className={status.classe} aria-hidden="true">{status.icone}</i>}
        {valor}
      </span>
      {detalhe && <span className="bloco-detalhe">{detalhe}</span>}
    </div>
  )
}

// Indicadores de produção e qualidade do turno
export function IndicadoresTurno({ turno }) {
  if (!turno) return null
  const fpy = turno.produzidos > 0 ? (turno.aprovadosDePrimeira * 100) / turno.produzidos : null
  const emRetrabalho = turno.emRetrabalho > 0
    ? { classe: 'critico', icone: '⚠' }
    : null

  return (
    <section className="painel cartao">
      <h2>Produção do turno</h2>
      <div className="grade-blocos">
        <Bloco rotulo="Produzidos" valor={fmtNum(turno.produzidos)} detalhe={`${fmtNum(turno.entradas)} entraram na linha`} />
        <Bloco rotulo="Aprovados de 1ª" valor={fmtNum(turno.aprovadosDePrimeira)} detalhe={`${fmtPct(fpy)} sem nenhum defeito`} />
        <Bloco rotulo="Retrabalhos" valor={fmtNum(turno.retrabalhos)}
          detalhe={`${fmtNum(turno.aprovadosComRetrabalho)} aprovados após retrabalho`} />
        <Bloco rotulo="Em retrabalho" valor={fmtNum(turno.emRetrabalho)} status={emRetrabalho}
          detalhe="motores na linha com defeito em aberto" />
        <Bloco rotulo="Reprovados" valor={fmtNum(turno.reprovados)} detalhe="saíram com defeito em aberto" />
        <Bloco rotulo="Defeitos registrados" valor={fmtNum(turno.defeitosRegistrados)} detalhe="neste turno" />
      </div>
    </section>
  )
}

// Gráfico de barras: aprovados por hora, com a linha do ritmo necessário para a meta
export function GraficoHoras({ turno, meta }) {
  const [destaque, setDestaque] = useState(null)
  if (!turno) return null

  const horas = Object.entries(turno.aprovadosPorHora)
  const ritmoMeta = horas.length ? meta / horas.length : 0
  const maximo = Math.max(1, ritmoMeta, ...horas.map(([, v]) => v))
  const horaAtual = `${new Date().getHours()}h`

  return (
    <section className="painel cartao">
      <h2>Aprovados por hora</h2>
      <div className="grafico" role="img"
        aria-label={`Aprovados por hora: ${horas.map(([h, v]) => `${h} ${v}`).join(', ')}`}>
        <div className="grafico-area">
          <div className="grafico-ref" style={{ bottom: `${(ritmoMeta / maximo) * 100}%` }}>
            <span>ritmo da meta {fmtDec(ritmoMeta)}/h</span>
          </div>
          {horas.map(([hora, valor]) => (
            <div key={hora} className="grafico-coluna"
              onMouseEnter={() => setDestaque(hora)} onMouseLeave={() => setDestaque(null)}>
              {destaque === hora && <span className="grafico-dica">{hora}: {fmtNum(valor)} aprovados</span>}
              <div className={`grafico-barra ${destaque && destaque !== hora ? 'apagada' : ''}`}
                style={{ height: `${(valor / maximo) * 100}%` }} />
            </div>
          ))}
        </div>
        <div className="grafico-eixo">
          {horas.map(([hora]) => (
            <span key={hora} className={hora === horaAtual ? 'atual' : ''}>{hora}</span>
          ))}
        </div>
      </div>
    </section>
  )
}

// Resumo geral de toda a linha (todos os turnos)
export function ResumoGeral({ resumo }) {
  if (!resumo) return null
  return (
    <section className="painel cartao">
      <h2>Linha · todos os turnos</h2>
      <dl className="lista-resumo">
        <div><dt>Motores produzidos</dt><dd>{fmtNum(resumo.finalizados)}</dd></div>
        <div><dt>Taxa de aprovação</dt><dd>{fmtPct(resumo.taxaAprovacaoPct)}</dd></div>
        <div><dt>Aprovados / reprovados</dt><dd>{fmtNum(resumo.aprovados)} / {fmtNum(resumo.reprovados)}</dd></div>
        <div><dt>Tempo médio de linha</dt><dd>{fmtMinutos(resumo.tempoMedioLinhaMin)}</dd></div>
        <div><dt>Defeitos em aberto</dt><dd>{fmtNum(resumo.defeitosEmAberto)}</dd></div>
      </dl>
    </section>
  )
}
