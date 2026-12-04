import { useMemo } from 'react'
import { Canvas } from '@react-three/fiber'
import { Cenario } from './Cenario'
import { Motores } from './Motores'
import { Navegacao } from './Navegacao'
import { Posto } from './Posto'
import { COR, fimDaLinha, inicioDaLinha, xDoPosto } from './constantes'

// Cena 3D da fábrica: linha, postos, motores e a navegação da câmera
// camadaEtiquetas: div fixa (fora do canvas) onde ficam as etiquetas dos postos
export default function Fabrica({ linha, selecionado, onSelecionar, modo, foco, progressoMeta, camadaEtiquetas }) {
  const total = Math.max(linha.length, 1)
  const inicio = inicioDaLinha(total)
  const fim = fimDaLinha(total)

  // Posição X de cada posto (por id) e do último posto
  const xPorPosto = useMemo(() => {
    const mapa = {}
    linha.forEach((p, i) => { mapa[p.idPosto] = xDoPosto(i, total) })
    mapa.ultimo = xDoPosto(total - 1, total)
    return mapa
  }, [linha, total])

  return (
    <Canvas
      className="cena"
      shadows
      flat
      dpr={[1, 2]}
      camera={{ position: [-11, 24, 36], fov: 35, near: 0.05, far: 300 }}
    >
      <color attach="background" args={[COR.fundo]} />
      <fog attach="fog" args={[COR.fundo, 55, 130]} />
      <hemisphereLight args={['#ffffff', '#4b3d8f', 1.15]} />
      <directionalLight
        position={[-14, 26, 16]}
        intensity={1.9}
        castShadow
        shadow-mapSize={[2048, 2048]}
        shadow-camera-left={-35}
        shadow-camera-right={35}
        shadow-camera-top={25}
        shadow-camera-bottom={-25}
        shadow-bias={-0.0004}
      />

      <Cenario inicio={inicio} fim={fim} progressoMeta={progressoMeta} />
      {linha.map((posto, i) => (
        <Posto key={posto.idPosto} posto={posto} x={xDoPosto(i, total)}
          selecionado={selecionado === posto.idPosto} onSelecionar={onSelecionar} modo={modo}
          camadaEtiquetas={camadaEtiquetas} />
      ))}
      <Motores linha={linha} xPorPosto={xPorPosto} inicio={inicio} fim={fim} />
      <Navegacao modo={modo} foco={foco} xPorPosto={xPorPosto} inicio={inicio} />
    </Canvas>
  )
}
