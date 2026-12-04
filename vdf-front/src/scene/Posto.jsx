import { useRef, useState } from 'react'
import { useFrame } from '@react-three/fiber'
import { Html } from '@react-three/drei'
import { MaquinaDoPosto, TorreSinal } from './Maquinas'
import { Pessoa } from './Pecas'
import { COR } from './constantes'

// Um posto de trabalho: área no chão, máquina, operador, torre de sinal e etiqueta clicável
export function Posto({ posto, x, selecionado, onSelecionar, modo, camadaEtiquetas }) {
  const [hover, setHover] = useState(false)
  const anel = useRef()

  useFrame(({ clock }) => {
    if (!anel.current) return
    const pulso = 0.5 + 0.5 * Math.sin(clock.elapsedTime * 3)
    anel.current.material.opacity = selecionado ? 0.55 + pulso * 0.35 : hover ? 0.35 : 0
    anel.current.scale.setScalar(selecionado ? 1 + pulso * 0.03 : 1)
  })

  const estado = posto.livre ? 'livre' : posto.temDefeitoEmAberto ? 'defeito' : 'ok'
  const selecionar = (e) => {
    e.stopPropagation()
    onSelecionar(posto.idPosto)
  }

  return (
    <group position={[x, 0, 0]}>
      {/* área do posto no chão (clicável) */}
      <group
        onClick={selecionar}
        onPointerOver={(e) => { e.stopPropagation(); setHover(true); document.body.style.cursor = 'pointer' }}
        onPointerOut={() => { setHover(false); document.body.style.cursor = '' }}
      >
        <mesh position={[0, 0.012, -0.4]} rotation={[-Math.PI / 2, 0, 0]} receiveShadow>
          <planeGeometry args={[5.2, 6.4]} />
          <meshStandardMaterial color={COR.chaoMarca} />
        </mesh>
        <mesh ref={anel} position={[0, 0.03, -0.4]} rotation={[-Math.PI / 2, 0, 0]}>
          <ringGeometry args={[3.0, 3.25, 48]} />
          <meshBasicMaterial color={COR.amarelo} transparent opacity={0} depthWrite={false} />
        </mesh>
        <MaquinaDoPosto tipo={posto.maquinaTipo} ativo={!posto.livre} defeito={posto.temDefeitoEmAberto} />
        <TorreSinal estado={estado} position={[2.1, 0, -1.4]} />
        {!posto.livre && (
          <Pessoa position={[0.35, 0, 1.75]} rotation={[0, Math.PI, 0]} trabalhando />
        )}
      </group>

      <Html position={[0, 5.7, -0.4]} center distanceFactor={modo === 'caminhar' ? 6 : 16} zIndexRange={[20, 0]}
        portal={camadaEtiquetas}>
        <button type="button" className={`etiqueta-posto ${estado} ${selecionado ? 'ativa' : ''}`}
          onClick={() => onSelecionar(posto.idPosto)}>
          <span className="etiqueta-ordem">{posto.ordem}</span>
          <span className="etiqueta-texto">
            <strong>{posto.posto}</strong>
            <small>
              <i className={`ponto ${estado}`} aria-hidden="true" />
              {posto.livre ? 'Livre' : posto.numeroSerie}
              {posto.temDefeitoEmAberto && ' · ⚠ defeito'}
            </small>
          </span>
        </button>
      </Html>
    </group>
  )
}
