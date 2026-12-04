import { useLayoutEffect, useMemo, useRef } from 'react'
import { useFrame } from '@react-three/fiber'
import { Line } from '@react-three/drei'
import * as THREE from 'three'
import { Caixa, Cilindro, Palete, Pessoa } from './Pecas'
import { ALTURA_ESTEIRA, COR } from './constantes'

const ESPACO_RIPAS = 0.42

// Esteira contínua do começo ao fim da linha, com ripas que se movem
export function Esteira({ inicio, fim }) {
  const comprimento = fim - inicio
  const quantidade = Math.floor(comprimento / ESPACO_RIPAS)
  const ripas = useRef()
  const deslocamento = useRef(0)
  const auxiliar = useMemo(() => new THREE.Object3D(), [])

  const posicionar = () => {
    for (let i = 0; i < quantidade; i++) {
      const x = inicio + ((i * ESPACO_RIPAS + deslocamento.current) % comprimento)
      auxiliar.position.set(x, ALTURA_ESTEIRA - 0.02, 0)
      auxiliar.updateMatrix()
      ripas.current.setMatrixAt(i, auxiliar.matrix)
    }
    ripas.current.instanceMatrix.needsUpdate = true
  }

  useLayoutEffect(posicionar)
  useFrame((_, dt) => {
    deslocamento.current = (deslocamento.current + Math.min(dt, 0.1) * 0.8) % comprimento
    posicionar()
  })

  const pernas = []
  for (let x = inicio + 0.6; x < fim; x += 3) pernas.push(x)

  return (
    <group>
      <Caixa args={[comprimento, 0.22, 1.7]} position={[(inicio + fim) / 2, ALTURA_ESTEIRA - 0.16, 0]} cor={COR.esteira} />
      <instancedMesh ref={ripas} args={[null, null, quantidade]} receiveShadow>
        <boxGeometry args={[0.32, 0.05, 1.5]} />
        <meshStandardMaterial color={COR.ripa} roughness={0.8} />
      </instancedMesh>
      {[-0.9, 0.9].map((z) => (
        <Caixa key={z} args={[comprimento, 0.12, 0.1]} position={[(inicio + fim) / 2, ALTURA_ESTEIRA + 0.06, z]} cor={COR.cinza} />
      ))}
      {pernas.map((x) =>
        [-0.7, 0.7].map((z) => (
          <Caixa key={`${x}${z}`} args={[0.12, ALTURA_ESTEIRA - 0.25, 0.12]} position={[x, (ALTURA_ESTEIRA - 0.25) / 2, z]} cor={COR.cinzaMedio} />
        )),
      )}
      {/* rampa de saída até as caixas */}
      <Caixa args={[1.6, 0.1, 1.4]} position={[fim + 0.75, ALTURA_ESTEIRA - 0.35, 0]} rotation={[0, 0, -0.35]} cor={COR.cinzaMedio} />
    </group>
  )
}

// Caminhos claros no chão, como na ilustração
function Caminhos({ inicio, fim }) {
  const linhas = [
    [[inicio - 6, 0.02, 4.5], [fim + 6, 0.02, 4.5]],
    [[inicio - 6, 0.02, -4.6], [fim + 6, 0.02, -4.6]],
    [[inicio - 6, 0.02, -4.6], [inicio - 6, 0.02, 4.5]],
    [[fim + 6, 0.02, -4.6], [fim + 6, 0.02, 4.5]],
    [[inicio - 3, 0.02, -4.6], [inicio - 3, 0.02, -8], [inicio - 9, 0.02, -8]],
    [[fim + 2, 0.02, 4.5], [fim + 2, 0.02, 8], [fim + 9, 0.02, 8]],
  ]
  return linhas.map((pontos, i) => (
    <Line key={i} points={pontos} color={COR.caminho} lineWidth={1.6} dashed dashSize={0.6} gapSize={0.35} />
  ))
}

// Elementos em volta da linha: pórtico, terminal, supervisor, paletes de entrada e de saída
export function Cenario({ inicio, fim, progressoMeta }) {
  // Paletes de saída enchem conforme os aprovados do turno se aproximam da meta (até 16 caixas)
  const caixas = Math.round(Math.min(1, Math.max(0, progressoMeta)) * 16)

  return (
    <group>
      <mesh rotation={[-Math.PI / 2, 0, 0]} receiveShadow>
        <planeGeometry args={[400, 400]} />
        <meshStandardMaterial color={COR.chao} />
      </mesh>
      <Caminhos inicio={inicio} fim={fim} />
      <Esteira inicio={inicio} fim={fim} />

      {/* pórtico amarelo sobre a linha */}
      {[inicio - 0.5, (inicio + fim) / 2, fim + 0.5].map((x) => (
        <Caixa key={x} args={[0.45, 6, 0.45]} position={[x, 3, -3.6]} cor={COR.azul} />
      ))}
      <Caixa args={[fim - inicio + 1.6, 0.5, 0.6]} position={[(inicio + fim) / 2, 6.1, -3.6]} cor={COR.amarelo} />

      {/* terminal de controle e supervisor */}
      <group position={[inicio - 2.6, 0, -3.2]} rotation={[0, 0.5, 0]}>
        <Caixa args={[0.9, 1.3, 0.6]} position={[0, 0.65, 0]} cor={COR.cinza} />
        <Caixa args={[1.1, 1.3, 0.22]} position={[0, 1.95, 0]} rotation={[-0.18, 0, 0]} cor={COR.cinza} />
        <Caixa args={[0.86, 0.9, 0.04]} position={[0, 2.0, 0.12]} rotation={[-0.18, 0, 0]} cor="#1b2340" emissivo={COR.tela} brilho={0.7} sombra={false} />
        <Caixa args={[0.86, 0.12, 0.3]} position={[0, 1.33, 0.2]} cor={COR.cinzaMedio} />
      </group>
      <Pessoa position={[inicio - 4.2, 0, -1.6]} rotation={[0, 0.9, 0]} cor="#3a3a4e" capacete={false} tablet />

      {/* entrada: palete com motores/peças e carregador com paleteira */}
      <Palete caixas={8} position={[inicio - 1.8, 0, 2.9]} />
      <group position={[inicio - 4.4, 0, 3.4]} rotation={[0, -0.6, 0]}>
        <Pessoa position={[0, 0, -0.6]} />
        <Caixa args={[0.5, 0.12, 1.1]} position={[0, 0.12, 0.25]} cor={COR.laranja} />
        <Cilindro args={[0.03, 0.03, 1.0, 6]} position={[0, 0.6, -0.3]} rotation={[0.35, 0, 0]} cor={COR.cinzaEscuro} />
      </group>

      {/* saída: paletes que enchem com o turno */}
      <Palete caixas={Math.min(8, caixas)} position={[fim + 2.8, 0, -1.2]} />
      <Palete caixas={Math.max(0, caixas - 8)} position={[fim + 2.8, 0, 1.2]} />

      {/* estoque ao fundo */}
      {[0, 1, 2].map((i) => (
        <Palete key={i} caixas={12} position={[fim + 6.5, 0, -6 + i * 2.1]} />
      ))}
    </group>
  )
}
