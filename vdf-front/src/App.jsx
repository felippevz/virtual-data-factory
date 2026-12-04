import { useCallback, useEffect, useRef, useState } from 'react'
import { API_URL, useEventos, useMeta, usePolling } from './api'
import Fabrica from './scene/Fabrica'
import { Topo } from './ui/Topo'
import { GraficoHoras, IndicadoresTurno, PainelMeta, ResumoGeral } from './ui/Indicadores'
import { PainelPosto } from './ui/PainelPosto'
import { Ajuda, BarraPostos, Eventos } from './ui/Rodape'

export default function App() {
  const linha = usePolling('/linha', 1500)
  const resumo = usePolling('/resumo', 5000)
  const turno = usePolling('/resumo/turno', 4000)
  const [meta, setMeta] = useMeta()
  const [selecionado, setSelecionado] = useState(null)
  const [modo, setModo] = useState('aerea')
  const [foco, setFoco] = useState({ id: null, n: 0 })
  const [indicadoresAbertos, setIndicadoresAbertos] = useState(true)
  const camadaEtiquetas = useRef(null)

  const postos = linha.dados ?? []
  const online = !linha.erro
  const eventos = useEventos(linha.dados)
  const postoSelecionado = postos.find((p) => p.idPosto === selecionado)

  const selecionar = useCallback((id) => {
    setSelecionado(id)
    setFoco((f) => ({ id, n: f.n + 1 }))
  }, [])

  const visaoGeral = useCallback(() => {
    setSelecionado(null)
    setFoco((f) => ({ id: null, n: f.n + 1 }))
  }, [])

  // Ao trocar de modo, a câmera vai para o posto aberto (ou para a visão geral / começo da linha)
  const trocarModo = (novo) => {
    setModo(novo)
    setFoco((f) => ({ id: selecionado, n: f.n + 1 }))
  }

  // Atalhos: 1–9 abre o posto daquela ordem, Esc fecha
  useEffect(() => {
    const tecla = (e) => {
      if (['INPUT', 'TEXTAREA'].includes(e.target?.tagName)) return
      if (e.key === 'Escape') setSelecionado(null)
      const ordem = Number(e.key)
      if (ordem >= 1 && ordem <= 9) {
        const posto = postos.find((p) => p.ordem === ordem)
        if (posto) selecionar(posto.idPosto)
      }
    }
    window.addEventListener('keydown', tecla)
    return () => window.removeEventListener('keydown', tecla)
  }, [postos, selecionar])

  const erroTurno = turno.status === 404 ? 'Nenhum turno de trabalho em andamento' : turno.erro
  const progressoMeta = turno.dados ? turno.dados.aprovados / meta : 0

  return (
    <div className={`app ${postoSelecionado ? 'com-posto' : ''}`}>
      <Fabrica linha={postos} selecionado={selecionado} onSelecionar={selecionar}
        modo={modo} foco={foco} progressoMeta={progressoMeta} camadaEtiquetas={camadaEtiquetas} />
      {/* Camada fixa das etiquetas dos postos: um container estável evita que o <Html> do drei
          recrie o root da etiqueta no primeiro render e perca o conteúdo */}
      <div className="camada-etiquetas" ref={camadaEtiquetas} />

      <Topo turno={turno.dados} erroTurno={erroTurno} online={online}
        modo={modo} onModo={trocarModo} onVisaoGeral={visaoGeral} />

      <button type="button" className="painel botao-indicadores" onClick={() => setIndicadoresAbertos(!indicadoresAbertos)}
        aria-expanded={indicadoresAbertos}>
        {indicadoresAbertos ? 'Ocultar indicadores' : 'Indicadores'}
      </button>

      {indicadoresAbertos && (
        <div className="coluna-esquerda">
          <PainelMeta turno={turno.dados} erro={erroTurno} meta={meta} onMeta={setMeta} />
          <IndicadoresTurno turno={turno.dados} />
          <GraficoHoras turno={turno.dados} meta={meta} />
          <ResumoGeral resumo={resumo.dados} />
        </div>
      )}

      {postoSelecionado && (
        <PainelPosto key={postoSelecionado.idPosto} posto={postoSelecionado} postos={postos}
          onFechar={() => setSelecionado(null)} onSelecionar={selecionar} />
      )}

      <div className="rodape">
        <Eventos eventos={eventos} />
        {postos.length > 0 && <BarraPostos postos={postos} selecionado={selecionado} onSelecionar={selecionar} />}
      </div>

      {!postoSelecionado && <Ajuda modo={modo} />}

      {!online && (
        <div className="aviso painel" role="alert">
          <strong><i className="critico" aria-hidden="true">✕</i> Sem conexão com a API</strong>
          <span>Não foi possível acessar {API_URL}. Confira se o MySQL (docker compose up -d) e a vdf-api estão rodando.</span>
        </div>
      )}
    </div>
  )
}
