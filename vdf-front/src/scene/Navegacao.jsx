import { useEffect, useRef } from 'react'
import { useFrame, useThree } from '@react-three/fiber'
import { OrbitControls } from '@react-three/drei'
import * as THREE from 'three'

const ALTURA_OLHOS = 1.7

// Teclas pressionadas (ignora quando o foco está num campo de texto)
function useTeclas() {
  const teclas = useRef(new Set())
  useEffect(() => {
    const digitando = (e) => ['INPUT', 'TEXTAREA', 'SELECT'].includes(e.target?.tagName)
    const baixo = (e) => { if (!digitando(e)) teclas.current.add(e.key.toLowerCase()) }
    const cima = (e) => teclas.current.delete(e.key.toLowerCase())
    const limpar = () => teclas.current.clear()
    window.addEventListener('keydown', baixo)
    window.addEventListener('keyup', cima)
    window.addEventListener('blur', limpar)
    return () => {
      window.removeEventListener('keydown', baixo)
      window.removeEventListener('keyup', cima)
      window.removeEventListener('blur', limpar)
    }
  }, [])
  return teclas
}

// Posição de câmera para cada situação
function poseVisaoGeral() {
  // alvo deslocado para a esquerda: a linha fica à direita da coluna de indicadores
  return { camera: new THREE.Vector3(-11, 24, 36), alvo: new THREE.Vector3(-5, 0, -1) }
}
function poseAereaPosto(x) {
  // um pouco afastado para caber a máquina inteira e a etiqueta do posto
  return { camera: new THREE.Vector3(x - 4.5, 9.5, 14), alvo: new THREE.Vector3(x + 0.6, 2.2, -0.6) }
}
function poseCaminharPosto(x) {
  const camera = new THREE.Vector3(x - 2.6, ALTURA_OLHOS, 7.8)
  const direcao = new THREE.Vector3(x + 0.4, 1.9, -0.6).sub(camera).normalize()
  return { camera, alvo: camera.clone().add(direcao.multiplyScalar(0.1)) }
}
function poseCaminharInicio(inicio) {
  const camera = new THREE.Vector3(inicio - 3, ALTURA_OLHOS, 6)
  const direcao = new THREE.Vector3(inicio + 6, 1.4, 0).sub(camera).normalize()
  return { camera, alvo: camera.clone().add(direcao.multiplyScalar(0.1)) }
}

// Navegação: arrastar para girar, scroll para zoom, WASD/setas para andar, voo até o posto escolhido
export function Navegacao({ modo, foco, xPorPosto, inicio }) {
  const controles = useRef()
  const teclas = useTeclas()
  const voo = useRef(null)
  const { camera } = useThree()

  // A pé, campo de visão mais aberto (como o olho); vista aérea, mais fechado (quase isométrico)
  useEffect(() => {
    camera.fov = modo === 'caminhar' ? 62 : 35
    camera.updateProjectionMatrix()
  }, [modo, camera])

  // Troca de modo ou de foco (posto escolhido / visão geral) dispara um "voo" da câmera
  useEffect(() => {
    const x = foco.id != null ? xPorPosto[foco.id] : null
    if (modo === 'caminhar') {
      voo.current = x != null ? poseCaminharPosto(x) : poseCaminharInicio(inicio)
    } else {
      voo.current = x != null ? poseAereaPosto(x) : poseVisaoGeral()
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [modo, foco.n])

  useFrame((_, delta) => {
    const c = controles.current
    if (!c) return
    const dt = Math.min(delta, 0.1)
    const t = teclas.current

    // Andar com WASD / setas, no plano do chão, relativo para onde a câmera olha
    const frente = new THREE.Vector3()
    camera.getWorldDirection(frente)
    frente.y = 0
    frente.normalize()
    const lado = new THREE.Vector3().crossVectors(frente, camera.up).normalize()
    const movimento = new THREE.Vector3()
    if (t.has('w') || t.has('arrowup')) movimento.add(frente)
    if (t.has('s') || t.has('arrowdown')) movimento.sub(frente)
    if (t.has('d') || t.has('arrowright')) movimento.add(lado)
    if (t.has('a') || t.has('arrowleft')) movimento.sub(lado)
    if (movimento.lengthSq() > 0) {
      const velocidade = (modo === 'caminhar' ? 5 : 14) * (t.has('shift') ? 2.2 : 1)
      movimento.normalize().multiplyScalar(velocidade * dt)
      camera.position.add(movimento)
      c.target.add(movimento)
      voo.current = null
    }

    if (voo.current) {
      const fator = 1 - Math.exp(-4 * dt)
      camera.position.lerp(voo.current.camera, fator)
      c.target.lerp(voo.current.alvo, fator)
      if (camera.position.distanceTo(voo.current.camera) < 0.02) voo.current = null
    }

    if (modo === 'caminhar') {
      const diferenca = ALTURA_OLHOS - camera.position.y
      if (!voo.current && Math.abs(diferenca) > 0.001) {
        camera.position.y += diferenca
        c.target.y += diferenca
      }
    }
  })

  const caminhar = modo === 'caminhar'
  return (
    <OrbitControls
      ref={controles}
      makeDefault
      enableDamping
      dampingFactor={0.12}
      enablePan={!caminhar}
      enableZoom={!caminhar}
      rotateSpeed={caminhar ? -0.35 : 0.6}
      minDistance={caminhar ? 0.05 : 4}
      maxDistance={caminhar ? 0.2 : 75}
      minPolarAngle={caminhar ? 0.6 : 0.15}
      maxPolarAngle={caminhar ? 2.3 : 1.42}
      onStart={() => { voo.current = null }}
    />
  )
}
