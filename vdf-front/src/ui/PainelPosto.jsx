import { useState } from 'react'
import { useAgora, usePolling } from '../api'
import { fmtDataHora, fmtDec, fmtDuracao, fmtHora, fmtMinutos, fmtNum, fmtPct, iniciais, segundosDesde } from '../formato'

const FUNCAO = { OPERADOR: 'Operador', INSPETOR: 'Inspetor de qualidade' }
const STATUS_MOTOR = { EM_PRODUCAO: 'Em produção', APROVADO: 'Aprovado', REPROVADO: 'Reprovado' }

// Painel lateral com todos os detalhes do posto escolhido
export function PainelPosto({ posto, postos, onFechar, onSelecionar }) {
  const [aba, setAba] = useState('agora')
  const indice = postos.findIndex((p) => p.idPosto === posto.idPosto)
  const anterior = postos[indice - 1]
  const proximo = postos[indice + 1]
  const estado = posto.livre ? 'livre' : posto.temDefeitoEmAberto ? 'defeito' : 'ok'

  return (
    <aside className="painel painel-posto" aria-label={`Detalhes do posto ${posto.posto}`}>
      <header className="posto-cabecalho">
        <div>
          <span className="texto-3">Posto {posto.ordem} de {postos.length} · {posto.maquinaTipo}</span>
          <h2>{posto.posto}</h2>
        </div>
        <button type="button" className="botao-icone" onClick={onFechar} aria-label="Fechar painel">✕</button>
      </header>

      <div className="posto-navegacao">
        <button type="button" className="botao-sec" disabled={!anterior} onClick={() => onSelecionar(anterior.idPosto)}>
          ‹ {anterior ? anterior.posto : 'Início da linha'}
        </button>
        <button type="button" className="botao-sec" disabled={!proximo} onClick={() => onSelecionar(proximo.idPosto)}>
          {proximo ? proximo.posto : 'Fim da linha'} ›
        </button>
      </div>

      <EstadoPosto posto={posto} estado={estado} />

      <div className="abas" role="tablist">
        {[['agora', 'Agora'], ['historico', 'Histórico'], ['sensores', 'Sensores']].map(([id, nome]) => (
          <button key={id} type="button" role="tab" aria-selected={aba === id} className={aba === id ? 'ativa' : ''}
            onClick={() => setAba(id)}>{nome}</button>
        ))}
      </div>

      {aba === 'agora' && <AbaAgora posto={posto} postos={postos} />}
      {aba === 'historico' && <AbaHistorico idPosto={posto.idPosto} />}
      {aba === 'sensores' && <AbaSensores idPosto={posto.idPosto} />}
    </aside>
  )
}

function EstadoPosto({ posto, estado }) {
  if (estado === 'livre') {
    return <p className="faixa-estado atencao"><i aria-hidden="true">●</i> Posto livre · aguardando o próximo motor</p>
  }
  if (estado === 'defeito') {
    return (
      <p className="faixa-estado critico">
        <i aria-hidden="true">⚠</i> Motor com {posto.defeitosEmAberto} defeito(s) em aberto
      </p>
    )
  }
  return <p className="faixa-estado bom"><i aria-hidden="true">✓</i> Operando normalmente</p>
}

// ---- Aba "Agora": motor atual, operador, caminho do motor e defeitos dele ----
function AbaAgora({ posto, postos }) {
  const agora = useAgora()
  const operador = usePolling(posto.livre ? null : `/operadores/${posto.idOperador}`, 30000)
  const caminho = usePolling(posto.livre ? null : `/passagens/motor/${posto.idMotor}`, 3000)
  const defeitos = usePolling(posto.livre ? null : `/defeitos/motor/${posto.idMotor}`, 3000)

  if (posto.livre) {
    return <p className="vazio">Nenhum motor neste posto agora. Veja o histórico do posto na aba ao lado.</p>
  }

  const passagens = caminho.dados ?? []
  const primeira = passagens[0]
  const op = operador.dados

  return (
    <div className="aba-conteudo">
      <section className="secao">
        <h3>Motor atual</h3>
        <div className="motor-destaque">
          <span className="motor-serie">{posto.numeroSerie}</span>
          <span className="chip">{STATUS_MOTOR.EM_PRODUCAO}</span>
        </div>
        <dl className="lista-resumo">
          <div><dt>No posto há</dt><dd className="numero-vivo">{fmtDuracao(segundosDesde(posto.dataEntrada, agora))}</dd></div>
          <div><dt>Entrou no posto</dt><dd>{fmtDataHora(posto.dataEntrada)}</dd></div>
          <div><dt>Entrou na linha</dt><dd>{primeira ? fmtDataHora(primeira.dataEntrada) : '–'}</dd></div>
          <div><dt>Tempo total na linha</dt><dd>{primeira ? fmtDuracao(segundosDesde(primeira.dataEntrada, agora)) : '–'}</dd></div>
        </dl>
      </section>

      <section className="secao">
        <h3>Operador responsável</h3>
        <div className="operador">
          <span className="avatar" aria-hidden="true">{iniciais(posto.operador)}</span>
          <div>
            <strong>{posto.operador}</strong>
            <span className="texto-3">
              {op ? `${FUNCAO[op.funcao] ?? op.funcao} · matrícula ${op.matricula} · turno ${op.turno.descricao}` : 'Carregando…'}
            </span>
          </div>
        </div>
      </section>

      <section className="secao">
        <h3>Caminho do motor na linha</h3>
        <ol className="caminho">
          {postos.map((p) => {
            const passagem = passagens.find((x) => x.posto.id === p.idPosto)
            const situacao = !passagem ? 'pendente' : passagem.dataSaida ? 'feito' : 'atual'
            return (
              <li key={p.idPosto} className={`caminho-passo ${situacao}`}>
                <span className="caminho-marca" aria-hidden="true">{situacao === 'feito' ? '✓' : p.ordem}</span>
                <div>
                  <strong>{p.posto}</strong>
                  <span className="texto-3">
                    {situacao === 'pendente' && 'Ainda não passou'}
                    {situacao === 'atual' && `Agora · ${passagem.operador.nome} · desde ${fmtHora(passagem.dataEntrada)}`}
                    {situacao === 'feito' &&
                      `${passagem.operador.nome} · ${fmtHora(passagem.dataEntrada)}–${fmtHora(passagem.dataSaida)} · ${fmtDuracao(
                        (new Date(passagem.dataSaida) - new Date(passagem.dataEntrada)) / 1000)}`}
                  </span>
                </div>
              </li>
            )
          })}
        </ol>
      </section>

      <section className="secao">
        <h3>Defeitos deste motor</h3>
        {defeitos.dados?.length ? (
          <ul className="lista-defeitos">
            {defeitos.dados.map((d) => <ItemDefeito key={d.id} defeito={d} mostrarPosto />)}
          </ul>
        ) : (
          <p className="vazio">{defeitos.carregando ? 'Carregando…' : 'Nenhum defeito registrado.'}</p>
        )}
      </section>
    </div>
  )
}

function ItemDefeito({ defeito, mostrarPosto, mostrarMotor }) {
  const aberto = defeito.dataResolucao == null
  const posto = defeito.passagem?.posto?.nome
  const motor = defeito.numeroSerie ?? defeito.passagem?.motor?.numeroSerie
  const tipo = defeito.tipo ?? defeito.tipoDefeito?.descricao
  const registrou = defeito.registradoPor ?? defeito.operadorRegistro?.nome
  const sanou = defeito.sanadoPor ?? defeito.operadorResolucao?.nome

  return (
    <li className={`defeito ${aberto ? 'aberto' : 'sanado'}`}>
      <div className="defeito-topo">
        <strong>{tipo}</strong>
        <span className={`chip ${aberto ? 'chip-critico' : 'chip-bom'}`}>
          <i aria-hidden="true">{aberto ? '⚠' : '✓'}</i> {aberto ? 'Em aberto' : 'Sanado'}
        </span>
      </div>
      <span className="texto-3">
        {mostrarMotor && motor && `${motor} · `}
        {mostrarPosto && posto && `${posto} · `}
        {fmtDataHora(defeito.dataHora)} · registrado por {registrou}
      </span>
      {defeito.observacao && <span className="texto-2">“{defeito.observacao}”</span>}
      {!aberto && (
        <span className="texto-2">
          Sanado por {sanou} em {fmtDataHora(defeito.dataResolucao)}: {defeito.solucao}
        </span>
      )}
    </li>
  )
}

// ---- Aba "Histórico": resumo do posto ----
function AbaHistorico({ idPosto }) {
  const resumo = usePolling(`/postos/${idPosto}/resumo`, 5000)
  const r = resumo.dados
  if (!r) return <p className="vazio">{resumo.erro || 'Carregando…'}</p>

  const tipos = Object.entries(r.defeitosPorTipo).sort((a, b) => b[1] - a[1])
  const maior = Math.max(1, ...tipos.map(([, v]) => v))

  return (
    <div className="aba-conteudo">
      <section className="secao">
        <div className="grade-blocos">
          <div className="bloco"><span className="bloco-rotulo">Motores que passaram</span><span className="bloco-valor">{fmtNum(r.motoresPassaram)}</span></div>
          <div className="bloco"><span className="bloco-rotulo">Tempo médio no posto</span><span className="bloco-valor">{fmtMinutos(r.tempoMedioNoPostoMin)}</span></div>
          <div className="bloco"><span className="bloco-rotulo">Defeitos</span><span className="bloco-valor">{fmtNum(r.totalDefeitos)}</span><span className="bloco-detalhe">{fmtNum(r.motoresComDefeito)} motores afetados</span></div>
          <div className="bloco"><span className="bloco-rotulo">Taxa de defeito</span><span className="bloco-valor">{fmtPct(r.taxaDefeitoPct)}</span><span className="bloco-detalhe">defeitos ÷ passagens</span></div>
          <div className={`bloco ${r.defeitosEmAberto ? 'bloco-critico' : ''}`}>
            <span className="bloco-rotulo">Defeitos em aberto</span>
            <span className="bloco-valor">{r.defeitosEmAberto > 0 && <i className="critico" aria-hidden="true">⚠</i>}{fmtNum(r.defeitosEmAberto)}</span>
          </div>
          <div className="bloco"><span className="bloco-rotulo">Motor atual</span><span className="bloco-valor bloco-valor-texto">{r.motorAtual ?? 'Livre'}</span></div>
        </div>
      </section>

      <section className="secao">
        <h3>Problemas por tipo</h3>
        {tipos.length ? (
          <ul className="barras-horizontais">
            {tipos.map(([tipo, qtd]) => (
              <li key={tipo} title={`${tipo}: ${qtd}`}>
                <span className="barra-rotulo">{tipo}</span>
                <span className="barra-trilho"><span className="barra-valor" style={{ width: `${(qtd / maior) * 100}%` }} /></span>
                <span className="barra-numero">{fmtNum(qtd)}</span>
              </li>
            ))}
          </ul>
        ) : <p className="vazio">Nenhum defeito registrado neste posto.</p>}
      </section>

      <section className="secao">
        <h3>Últimos defeitos e em quais motores</h3>
        {r.defeitos.length ? (
          <ul className="lista-defeitos">
            {r.defeitos.slice(0, 12).map((d) => <ItemDefeito key={d.id} defeito={d} mostrarMotor />)}
          </ul>
        ) : <p className="vazio">Nenhum defeito registrado neste posto.</p>}
      </section>
    </div>
  )
}

// ---- Aba "Sensores": última leitura da máquina ----
const STATUS_SENSOR = {
  Operando: { classe: 'bom', icone: '✓' },
  Alerta: { classe: 'critico', icone: '⚠' },
  Parada: { classe: 'atencao', icone: '■' },
}

function AbaSensores({ idPosto }) {
  const leitura = usePolling(`/registros-producao/posto/${idPosto}/ultima`, 30000)
  const l = leitura.dados
  if (!l) return <p className="vazio">{leitura.erro || 'Carregando…'}</p>

  const status = STATUS_SENSOR[l.status.descricao] ?? { classe: 'atencao', icone: '●' }
  const medidas = [
    ['Temperatura', `${fmtDec(l.temperaturaC)} °C`],
    ['Vibração', `${fmtDec(l.vibracaoMmS)} mm/s`],
    ['Consumo', `${fmtDec(l.consumoKwh)} kWh`],
    ['Velocidade', `${fmtNum(l.velocidadeRpm)} rpm`],
    ['Eficiência', fmtPct(l.eficienciaPct)],
    ['Qualidade', fmtPct(l.qualidadePct)],
    ['Produzidos', fmtNum(l.quantidadeProduzida)],
    ['Defeituosos', fmtNum(l.produtosDefeituosos)],
  ]

  return (
    <div className="aba-conteudo">
      <section className="secao">
        <div className="sensor-topo">
          <span className="texto-3">Última leitura · {fmtDataHora(l.dataHora)} · turno {l.turno.descricao}</span>
          <span className={`chip chip-${status.classe}`}><i aria-hidden="true">{status.icone}</i> {l.status.descricao}</span>
        </div>
        <div className="grade-blocos">
          {medidas.map(([rotulo, valor]) => (
            <div key={rotulo} className="bloco"><span className="bloco-rotulo">{rotulo}</span><span className="bloco-valor">{valor}</span></div>
          ))}
        </div>
        <p className="texto-3 nota">As máquinas enviam uma leitura a cada 30 minutos (RN34).</p>
      </section>
    </div>
  )
}
