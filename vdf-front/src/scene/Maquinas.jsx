import { useRef } from 'react'
import { useFrame } from '@react-three/fiber'
import { Caixa, CaixaPapelao, Cilindro } from './Pecas'
import { COR } from './constantes'

const suavizar = (atual, alvo, fator = 0.08) => atual + (alvo - atual) * fator

// Prensa: pórtico sobre a esteira com um martelo que desce no motor
export function Prensa({ ativo }) {
  const martelo = useRef()
  useFrame(({ clock }) => {
    const pulso = ativo ? Math.pow(0.5 + 0.5 * Math.sin(clock.elapsedTime * 2.2), 6) : 0
    martelo.current.position.y = suavizar(martelo.current.position.y, 3.45 - pulso * 0.85, 0.25)
  })
  return (
    <group>
      {[[-0.95, -1.25], [0.95, -1.25], [-0.95, 1.25], [0.95, 1.25]].map(([x, z]) => (
        <Caixa key={`${x}${z}`} args={[0.32, 4.2, 0.32]} position={[x, 2.1, z]} cor={COR.azul} />
      ))}
      <Caixa args={[2.5, 0.75, 3]} position={[0, 4.35, 0]} cor={COR.amarelo} />
      <Caixa args={[0.5, 0.5, 0.5]} position={[0, 4.95, 0]} cor={COR.amareloEscuro} />
      <group ref={martelo} position={[0, 3.45, 0]}>
        <Cilindro args={[0.12, 0.12, 1.2, 12]} position={[0, 0.6, 0]} cor="#c9ccd8" metal={0.6} />
        <Caixa args={[1.3, 0.9, 1.3]} cor={COR.amareloEscuro} />
        <Caixa args={[1.5, 0.14, 1.5]} position={[0, -0.52, 0]} cor={COR.cinzaMedio} />
      </group>
    </group>
  )
}

// CNC: cabine com janela e um cabeçote de usinagem que desce sobre o motor
export function CNC({ ativo }) {
  const cabecote = useRef()
  const ferramenta = useRef()
  const janela = useRef()
  useFrame(({ clock }, dt) => {
    const t = clock.elapsedTime
    cabecote.current.position.y = suavizar(cabecote.current.position.y, ativo ? 2.55 + Math.sin(t * 1.5) * 0.18 : 2.95)
    cabecote.current.position.x = suavizar(cabecote.current.position.x, ativo ? Math.sin(t * 0.8) * 0.35 : 0)
    if (ativo) ferramenta.current.rotation.y += dt * 25
    janela.current.material.emissiveIntensity = ativo ? 0.55 + Math.sin(t * 8) * 0.1 : 0.12
  })
  return (
    <group>
      <Caixa args={[2.8, 2.6, 1.7]} position={[0, 1.3, -2.35]} cor={COR.cinza} />
      <Caixa args={[2.84, 0.35, 1.74]} position={[0, 2.62, -2.35]} cor={COR.azul} />
      <mesh ref={janela} position={[0, 1.45, -1.49]}>
        <planeGeometry args={[1.9, 1.1]} />
        <meshStandardMaterial color="#1b2340" emissive={COR.tela} emissiveIntensity={0.12} />
      </mesh>
      <Caixa args={[0.5, 0.7, 0.08]} position={[1.05, 1.5, -1.47]} cor={COR.azulEscuro} emissivo="#5fa8ff" brilho={ativo ? 0.4 : 0.1} />
      {/* braço sobre a esteira */}
      <Caixa args={[0.4, 0.35, 2.6]} position={[0, 3.25, -1.0]} cor={COR.amarelo} />
      <group ref={cabecote} position={[0, 2.95, 0]}>
        <Caixa args={[0.55, 0.6, 0.55]} cor={COR.amareloEscuro} />
        <group ref={ferramenta} position={[0, -0.5, 0]}>
          <Cilindro args={[0.09, 0.03, 0.45, 8]} cor="#e2e4ee" metal={0.8} />
        </group>
      </group>
    </group>
  )
}

// Robô: braço industrial amarelo atrás da esteira + bobina de cobre girando
export function Robo({ ativo }) {
  const giro = useRef()
  const ombro = useRef()
  const cotovelo = useRef()
  const bobina = useRef()
  useFrame(({ clock }, dt) => {
    const t = clock.elapsedTime
    giro.current.rotation.y = suavizar(giro.current.rotation.y, ativo ? Math.sin(t * 0.9) * 0.45 : 0)
    ombro.current.rotation.x = suavizar(ombro.current.rotation.x, ativo ? 0.5 + Math.sin(t * 1.7) * 0.12 : 0.15)
    cotovelo.current.rotation.x = suavizar(cotovelo.current.rotation.x, ativo ? 0.75 + Math.sin(t * 1.7 + 1) * 0.18 : 1.2)
    if (ativo) bobina.current.rotation.x += dt * 4
  })
  return (
    <group>
      <group position={[-0.4, 0, -2.0]}>
        <Cilindro args={[0.6, 0.7, 0.35, 24]} position={[0, 0.18, 0]} cor={COR.azulEscuro} />
        <group ref={giro} position={[0, 0.35, 0]}>
          <Cilindro args={[0.38, 0.45, 0.5, 20]} position={[0, 0.25, 0]} cor={COR.amarelo} />
          <group ref={ombro} position={[0, 0.6, 0]}>
            <Cilindro args={[0.22, 0.22, 0.6, 16]} rotation={[0, 0, Math.PI / 2]} cor={COR.cinzaEscuro} />
            <Caixa args={[0.32, 1.5, 0.32]} position={[0, 0.75, 0]} cor={COR.amarelo} />
            <group ref={cotovelo} position={[0, 1.5, 0]}>
              <Cilindro args={[0.18, 0.18, 0.5, 16]} rotation={[0, 0, Math.PI / 2]} cor={COR.cinzaEscuro} />
              <Caixa args={[0.26, 0.26, 1.5]} position={[0, 0, 0.75]} cor={COR.amarelo} />
              <group position={[0, 0, 1.55]}>
                <Caixa args={[0.34, 0.2, 0.2]} cor={COR.cinzaEscuro} />
                <Caixa args={[0.06, 0.28, 0.08]} position={[-0.12, -0.2, 0.04]} cor={COR.cinzaMedio} />
                <Caixa args={[0.06, 0.28, 0.08]} position={[0.12, -0.2, 0.04]} cor={COR.cinzaMedio} />
              </group>
            </group>
          </group>
        </group>
      </group>
      {/* bobinadeira */}
      <group position={[1.25, 0, -2.1]}>
        <Caixa args={[1.0, 0.9, 0.9]} position={[0, 0.45, 0]} cor={COR.cinza} />
        <Caixa args={[0.12, 0.8, 0.12]} position={[-0.4, 1.3, 0]} cor={COR.azul} />
        <Caixa args={[0.12, 0.8, 0.12]} position={[0.4, 1.3, 0]} cor={COR.azul} />
        <group ref={bobina} position={[0, 1.45, 0]} rotation={[0, 0, Math.PI / 2]}>
          <Cilindro args={[0.32, 0.32, 0.6, 20]} cor={COR.cobre} metal={0.5} />
          <Cilindro args={[0.42, 0.42, 0.06, 20]} position={[0, 0.32, 0]} cor={COR.cinzaEscuro} />
          <Cilindro args={[0.42, 0.42, 0.06, 20]} position={[0, -0.32, 0]} cor={COR.cinzaEscuro} />
        </group>
      </group>
    </group>
  )
}

// Teste final: pórtico com feixe de inspeção + bancada de embalagem
export function TesteFinal({ ativo, defeito }) {
  const feixe = useRef()
  useFrame(({ clock }) => {
    const t = clock.elapsedTime
    feixe.current.visible = ativo
    feixe.current.position.x = Math.sin(t * 2.4) * 0.6
    feixe.current.material.opacity = 0.35 + Math.sin(t * 10) * 0.08
  })
  const corFeixe = defeito ? COR.defeito : COR.ok
  return (
    <group>
      <Caixa args={[0.35, 3.1, 0.35]} position={[0, 1.55, -1.25]} cor={COR.azul} />
      <Caixa args={[0.35, 3.1, 0.35]} position={[0, 1.55, 1.25]} cor={COR.azul} />
      <Caixa args={[0.6, 0.5, 2.9]} position={[0, 3.3, 0]} cor={COR.amarelo} />
      <Caixa args={[0.4, 0.15, 2.2]} position={[0, 2.98, 0]} cor={COR.cinzaEscuro} emissivo={corFeixe} brilho={ativo ? 0.9 : 0} />
      <mesh ref={feixe} position={[0, 2.0, 0]}>
        <boxGeometry args={[0.04, 1.9, 2.1]} />
        <meshStandardMaterial color={corFeixe} emissive={corFeixe} emissiveIntensity={1} transparent opacity={0.35} depthWrite={false} />
      </mesh>
      {/* bancada de embalagem com monitor */}
      <group position={[0.2, 0, -2.4]}>
        <Caixa args={[2.2, 0.9, 1.0]} position={[0, 0.45, 0]} cor={COR.cinza} />
        <CaixaPapelao position={[-0.6, 1.18, 0]} />
        <CaixaPapelao position={[0.15, 1.18, 0.05]} tamanho={0.6} />
        <Caixa args={[0.06, 0.6, 0.06]} position={[0.8, 1.2, -0.2]} cor={COR.cinzaEscuro} />
        <Caixa args={[0.7, 0.45, 0.05]} position={[0.8, 1.6, -0.18]} cor="#1b2340" emissivo={corFeixe} brilho={ativo ? 0.5 : 0.1} />
      </group>
    </group>
  )
}

// Torre de sinalização: verde = motor ok, vermelho = defeito em aberto, amarelo = posto livre
export function TorreSinal({ estado, ...props }) {
  const vermelho = useRef()
  useFrame(({ clock }) => {
    if (vermelho.current) {
      vermelho.current.material.emissiveIntensity = estado === 'defeito' ? (Math.sin(clock.elapsedTime * 8) > 0 ? 1.2 : 0.2) : 0.05
    }
  })
  const luz = (cor, aceso) => ({ color: aceso ? cor : '#4a4860', emissive: cor, emissiveIntensity: aceso ? 1 : 0.03 })
  return (
    <group {...props}>
      <Cilindro args={[0.05, 0.05, 1.6, 8]} position={[0, 0.8, 0]} cor={COR.cinzaEscuro} />
      <mesh ref={vermelho} position={[0, 1.95, 0]}>
        <cylinderGeometry args={[0.13, 0.13, 0.22, 16]} />
        <meshStandardMaterial {...luz(COR.defeito, estado === 'defeito')} />
      </mesh>
      <mesh position={[0, 1.72, 0]}>
        <cylinderGeometry args={[0.13, 0.13, 0.22, 16]} />
        <meshStandardMaterial {...luz(COR.livre, estado === 'livre')} />
      </mesh>
      <mesh position={[0, 1.49, 0]}>
        <cylinderGeometry args={[0.13, 0.13, 0.22, 16]} />
        <meshStandardMaterial {...luz(COR.ok, estado === 'ok')} />
      </mesh>
    </group>
  )
}

export function MaquinaDoPosto({ tipo, ativo, defeito }) {
  const nome = (tipo || '').toLowerCase()
  if (nome.startsWith('prensa')) return <Prensa ativo={ativo} />
  if (nome.startsWith('cnc')) return <CNC ativo={ativo} />
  if (nome.startsWith('rob')) return <Robo ativo={ativo} />
  return <TesteFinal ativo={ativo} defeito={defeito} />
}
