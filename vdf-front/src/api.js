import { useEffect, useRef, useState } from 'react'

export const API_URL = (import.meta.env.VITE_API_URL || 'http://localhost:8081').replace(/\/$/, '')

// GET na vdf-api. Erros da API vêm como {"erro": "..."}
export async function api(caminho) {
  const resposta = await fetch(API_URL + caminho)
  const texto = await resposta.text()
  const dados = texto ? JSON.parse(texto) : null
  if (!resposta.ok) {
    const erro = new Error(dados?.erro || `HTTP ${resposta.status}`)
    erro.status = resposta.status
    throw erro
  }
  return dados
}

// Busca um endpoint e repete a cada "intervalo" ms. caminho null = não busca.
export function usePolling(caminho, intervalo) {
  const [estado, setEstado] = useState({ dados: null, erro: null, status: null, carregando: true })

  useEffect(() => {
    // Endpoint mudou (ex.: outro motor no posto): descarta os dados do anterior
    setEstado({ dados: null, erro: null, status: null, carregando: Boolean(caminho) })
    if (!caminho) return undefined
    let vivo = true
    let timer

    const buscar = async () => {
      try {
        const dados = await api(caminho)
        if (vivo) setEstado({ dados, erro: null, status: 200, carregando: false })
      } catch (erro) {
        if (vivo) setEstado((s) => ({ ...s, erro: erro.message, status: erro.status ?? 0, carregando: false }))
      }
      if (vivo) timer = setTimeout(buscar, intervalo)
    }

    buscar()
    return () => {
      vivo = false
      clearTimeout(timer)
    }
  }, [caminho, intervalo])

  return estado
}

// Relógio que atualiza a cada segundo (para contadores "há 2:35")
export function useAgora(intervalo = 1000) {
  const [agora, setAgora] = useState(() => Date.now())
  useEffect(() => {
    const timer = setInterval(() => setAgora(Date.now()), intervalo)
    return () => clearInterval(timer)
  }, [intervalo])
  return agora
}

// Meta de motores aprovados por turno, guardada no navegador
export function useMeta(padrao = 300) {
  const [meta, setMeta] = useState(() => {
    try {
      const salvo = Number(localStorage.getItem('vdf.meta'))
      return salvo > 0 ? salvo : padrao
    } catch {
      return padrao
    }
  })
  const salvar = (valor) => {
    const numero = Math.max(1, Math.round(Number(valor) || padrao))
    setMeta(numero)
    try {
      localStorage.setItem('vdf.meta', String(numero))
    } catch {
      /* navegador sem localStorage: a meta vale só nesta sessão */
    }
  }
  return [meta, salvar]
}

// Eventos da linha, descobertos comparando uma leitura de /linha com a anterior
export function useEventos(linha) {
  const [eventos, setEventos] = useState([])
  const anterior = useRef(null)
  const contador = useRef(0)

  useEffect(() => {
    if (!linha) return
    const atual = new Map(linha.filter((p) => !p.livre).map((p) => [p.idMotor, p]))
    const antes = anterior.current
    anterior.current = atual
    if (!antes) return

    const hora = new Date()
    const novos = []
    const adicionar = (tipo, texto, detalhe) =>
      novos.push({ id: ++contador.current, tipo, texto, detalhe, hora })

    for (const [id, p] of atual) {
      const a = antes.get(id)
      if (!a) adicionar('entrada', `${p.numeroSerie} entrou na linha`, p.posto)
      else if (a.idPosto !== p.idPosto) adicionar('movimento', `${p.numeroSerie} → ${p.posto}`, p.operador)

      const defeitosAntes = a?.defeitosEmAberto ?? 0
      if (p.defeitosEmAberto > defeitosAntes) adicionar('defeito', `Defeito em ${p.numeroSerie}`, p.posto)
      if (a && p.defeitosEmAberto < defeitosAntes) adicionar('sanado', `Defeito sanado em ${p.numeroSerie}`, p.posto)
    }

    for (const [id, a] of antes) {
      if (atual.has(id)) continue
      api(`/motores/${id}`)
        .then((motor) => {
          const aprovado = motor.status === 'APROVADO'
          setEventos((lista) => [
            { id: ++contador.current, tipo: aprovado ? 'aprovado' : 'reprovado',
              texto: `${a.numeroSerie} saiu da linha`, detalhe: aprovado ? 'Aprovado' : 'Reprovado', hora: new Date() },
            ...lista,
          ].slice(0, 40))
        })
        .catch(() => {})
    }

    if (novos.length) setEventos((lista) => [...novos.reverse(), ...lista].slice(0, 40))
  }, [linha])

  return eventos
}
