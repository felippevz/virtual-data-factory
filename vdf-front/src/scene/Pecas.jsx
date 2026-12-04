import { useRef } from 'react'
import { useFrame } from '@react-three/fiber'
import { COR } from './constantes'

// Peças simples reaproveitadas em toda a cena
export function Caixa({ args = [1, 1, 1], cor, emissivo, brilho = 0, sombra = true, ...props }) {
  return (
    <mesh castShadow={sombra} receiveShadow {...props}>
      <boxGeometry args={args} />
      <meshStandardMaterial color={cor} roughness={0.75} metalness={0.05}
        emissive={emissivo || '#000000'} emissiveIntensity={brilho} />
    </mesh>
  )
}

export function Cilindro({ args = [0.5, 0.5, 1, 24], cor, emissivo, brilho = 0, metal = 0.1, ...props }) {
  return (
    <mesh castShadow receiveShadow {...props}>
      <cylinderGeometry args={args} />
      <meshStandardMaterial color={cor} roughness={0.55} metalness={metal}
        emissive={emissivo || '#000000'} emissiveIntensity={brilho} />
    </mesh>
  )
}

// Caixa de papelão com fita
export function CaixaPapelao({ tamanho = 0.7, ...props }) {
  return (
    <group {...props}>
      <Caixa args={[tamanho, tamanho * 0.8, tamanho]} cor={COR.caixa} />
      <Caixa args={[tamanho * 1.01, 0.02, tamanho * 0.22]} position={[0, tamanho * 0.4, 0]} cor={COR.caixaEscura} sombra={false} />
    </group>
  )
}

// Palete de madeira, opcionalmente com caixas empilhadas (2 x 2 por camada)
export function Palete({ caixas = 0, ...props }) {
  const posicoes = []
  for (let i = 0; i < caixas; i++) {
    const camada = Math.floor(i / 4)
    const k = i % 4
    posicoes.push([(k % 2) * 0.74 - 0.37, 0.18 + 0.3 + camada * 0.58, Math.floor(k / 2) * 0.74 - 0.37])
  }
  return (
    <group {...props}>
      <Caixa args={[1.6, 0.06, 1.6]} position={[0, 0.17, 0]} cor={COR.madeira} />
      {[-0.65, 0, 0.65].map((x) => (
        <Caixa key={x} args={[0.2, 0.14, 1.6]} position={[x, 0.07, 0]} cor={COR.caixaEscura} />
      ))}
      {posicoes.map((p, i) => <CaixaPapelao key={i} position={p} />)}
    </group>
  )
}

// Pessoa estilizada (operador, supervisor, carregador)
export function Pessoa({ cor = COR.macacao, capacete = true, trabalhando = false, tablet = false, ...props }) {
  const bracoE = useRef()
  const bracoD = useRef()

  useFrame(({ clock }) => {
    const t = clock.elapsedTime
    const alvoD = trabalhando ? -1.0 + Math.sin(t * 4) * 0.35 : tablet ? -0.9 : -0.05
    const alvoE = trabalhando ? -0.9 + Math.cos(t * 4) * 0.3 : tablet ? -0.7 : 0.05
    bracoD.current.rotation.x += (alvoD - bracoD.current.rotation.x) * 0.12
    bracoE.current.rotation.x += (alvoE - bracoE.current.rotation.x) * 0.12
  })

  const corEscura = '#24427a'
  return (
    <group {...props}>
      <Caixa args={[0.17, 0.8, 0.2]} position={[-0.12, 0.4, 0]} cor={corEscura} />
      <Caixa args={[0.17, 0.8, 0.2]} position={[0.12, 0.4, 0]} cor={corEscura} />
      <Caixa args={[0.5, 0.7, 0.3]} position={[0, 1.15, 0]} cor={cor} />
      <group ref={bracoE} position={[-0.33, 1.45, 0]}>
        <Caixa args={[0.13, 0.6, 0.14]} position={[0, -0.3, 0]} cor={cor} />
        <mesh position={[0, -0.63, 0]} castShadow><sphereGeometry args={[0.08, 12, 12]} /><meshStandardMaterial color={COR.pele} /></mesh>
      </group>
      <group ref={bracoD} position={[0.33, 1.45, 0]}>
        <Caixa args={[0.13, 0.6, 0.14]} position={[0, -0.3, 0]} cor={cor} />
        <mesh position={[0, -0.63, 0]} castShadow><sphereGeometry args={[0.08, 12, 12]} /><meshStandardMaterial color={COR.pele} /></mesh>
      </group>
      {tablet && <Caixa args={[0.34, 0.03, 0.24]} position={[0, 1.05, 0.42]} rotation={[0.5, 0, 0]} cor="#20202a" emissivo={COR.tela} brilho={0.4} />}
      <mesh position={[0, 1.7, 0]} castShadow><sphereGeometry args={[0.17, 16, 16]} /><meshStandardMaterial color={COR.pele} /></mesh>
      {capacete ? (
        <mesh position={[0, 1.74, 0]} castShadow>
          <sphereGeometry args={[0.19, 16, 8, 0, Math.PI * 2, 0, Math.PI / 2]} />
          <meshStandardMaterial color={COR.amarelo} />
        </mesh>
      ) : (
        <mesh position={[0, 1.78, -0.02]} castShadow>
          <sphereGeometry args={[0.175, 16, 8, 0, Math.PI * 2, 0, Math.PI / 2.4]} />
          <meshStandardMaterial color="#5a3b22" />
        </mesh>
      )}
    </group>
  )
}
