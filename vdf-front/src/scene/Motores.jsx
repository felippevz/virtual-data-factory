import { useEffect, useRef, useState } from 'react'
import { useFrame } from '@react-three/fiber'
import { Caixa, Cilindro } from './Pecas'
import { ALTURA_MOTOR, COR } from './constantes'

const VELOCIDADE = 3.5 // unidades por segundo na esteira

// Motor elétrico estilizado deitado no sentido da linha
export function MotorModelo({ defeito }) {
  const anel = useRef()
  const alerta = useRef()

  useFrame(({ clock }) => {
    const t = clock.elapsedTime
    if (anel.current) anel.current.material.emissiveIntensity = defeito ? 0.6 + Math.sin(t * 6) * 0.4 : 0.55
    if (alerta.current) {
      alerta.current.position.y = 0.95 + Math.sin(t * 3) * 0.08
      alerta.current.rotation.y = t * 1.5
    }
  })

  const corStatus = defeito ? COR.defeito : COR.ok
  return (
    <group>
      {/* corpo com aletas */}
      <Cilindro args={[0.36, 0.36, 0.9, 28]} rotation={[0, 0, Math.PI / 2]} cor="#8d93a8" metal={0.4} />
      {[-0.3, -0.15, 0, 0.15, 0.3].map((x) => (
        <Cilindro key={x} args={[0.4, 0.4, 0.05, 28]} position={[x, 0, 0]} rotation={[0, 0, Math.PI / 2]} cor="#6f7489" metal={0.4} />
      ))}
      {/* tampas, eixo e caixa de ligação */}
      <Cilindro args={[0.33, 0.33, 0.08, 28]} position={[0.49, 0, 0]} rotation={[0, 0, Math.PI / 2]} cor={COR.cinza} />
      <Cilindro args={[0.33, 0.33, 0.08, 28]} position={[-0.49, 0, 0]} rotation={[0, 0, Math.PI / 2]} cor={COR.cinza} />
      <Cilindro args={[0.06, 0.06, 0.35, 12]} position={[0.68, 0, 0]} rotation={[0, 0, Math.PI / 2]} cor="#c9ccd8" metal={0.7} />
      <Caixa args={[0.28, 0.16, 0.26]} position={[0, 0.42, 0]} cor={COR.azul} />
      <Caixa args={[0.7, 0.1, 0.6]} position={[0, -0.33, 0]} cor={COR.cinzaEscuro} />
      {/* anel de status: verde ok, vermelho com defeito em aberto */}
      <mesh ref={anel} position={[-0.38, 0, 0]} rotation={[0, Math.PI / 2, 0]}>
        <torusGeometry args={[0.4, 0.035, 10, 32]} />
        <meshStandardMaterial color={corStatus} emissive={corStatus} emissiveIntensity={0.55} />
      </mesh>
      {defeito && (
        <group ref={alerta} position={[0, 0.95, 0]}>
          <mesh>
            <octahedronGeometry args={[0.2, 0]} />
            <meshStandardMaterial color={COR.defeito} emissive={COR.defeito} emissiveIntensity={0.8} />
          </mesh>
        </group>
      )}
    </group>
  )
}

// Um motor andando na esteira até a posição alvo (posto atual ou saída da linha)
function MotorAnimado({ alvo, inicio, defeito, saindo, fim }) {
  const grupo = useRef()

  useFrame((_, dt) => {
    const g = grupo.current
    if (!g) return
    const distancia = alvo - g.position.x
    const passo = Math.sign(distancia) * Math.min(Math.abs(distancia), VELOCIDADE * Math.min(dt, 0.1))
    g.position.x += passo
    // Ao passar do fim da linha, o motor "cai" na caixa e some
    const escala = saindo ? Math.max(0, Math.min(1, (alvo - g.position.x) / 1.5)) : 1
    g.scale.setScalar(saindo && g.position.x > fim ? escala : 1)
  })

  return (
    <group ref={grupo} position={[inicio, ALTURA_MOTOR, 0]}>
      <MotorModelo defeito={defeito} />
    </group>
  )
}

// Controla os motores visíveis: os que estão nos postos e os que acabaram de sair
export function Motores({ linha, xPorPosto, inicio, fim }) {
  const [saindo, setSaindo] = useState([])
  const anterior = useRef(null)
  const posicaoInicial = useRef(new Map())

  const atuais = linha
    .filter((p) => !p.livre)
    .map((p) => ({ idMotor: p.idMotor, alvo: xPorPosto[p.idPosto], defeito: p.temDefeitoEmAberto }))

  // Na primeira leitura os motores já aparecem nos postos; depois, os novos vêm do começo da esteira
  for (const m of atuais) {
    if (!posicaoInicial.current.has(m.idMotor)) {
      posicaoInicial.current.set(m.idMotor, anterior.current === null ? m.alvo : inicio)
    }
  }

  const chaveLinha = atuais.map((m) => `${m.idMotor}:${m.alvo}:${m.defeito}`).join('|')
  useEffect(() => {
    const ids = new Set(atuais.map((m) => m.idMotor))
    if (anterior.current) {
      const sairam = [...anterior.current.values()].filter((m) => !ids.has(m.idMotor))
      if (sairam.length) {
        const agora = performance.now()
        setSaindo((lista) => [...lista, ...sairam.map((m) => ({ ...m, alvo: fim + 1.6, desde: agora }))])
      }
    }
    anterior.current = new Map(atuais.map((m) => [m.idMotor, m]))
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [chaveLinha])

  useEffect(() => {
    if (!saindo.length) return undefined
    const timer = setTimeout(() => {
      const agora = performance.now()
      setSaindo((lista) => lista.filter((m) => agora - m.desde < 6000))
    }, 1000)
    return () => clearTimeout(timer)
  }, [saindo])

  return (
    <>
      {atuais.map((m) => (
        <MotorAnimado key={m.idMotor} alvo={m.alvo} defeito={m.defeito} fim={fim}
          inicio={posicaoInicial.current.get(m.idMotor)} />
      ))}
      {saindo.filter((m) => !atuais.some((a) => a.idMotor === m.idMotor)).map((m) => (
        <MotorAnimado key={`s${m.idMotor}`} alvo={m.alvo} defeito={m.defeito} fim={fim} saindo
          inicio={xPorPosto.ultimo} />
      ))}
    </>
  )
}
