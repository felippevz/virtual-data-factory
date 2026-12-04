// Cores da cena (estilo ilustração isométrica: roxo, amarelo e azul)
export const COR = {
  fundo: '#6555ad',
  chao: '#5c4ba3',
  chaoMarca: '#6b5bb4',
  caminho: '#9a8fe0',
  azul: '#2563b0',
  azulEscuro: '#1b4a8c',
  amarelo: '#f5b20a',
  amareloEscuro: '#d99400',
  cinza: '#dde0ea',
  cinzaMedio: '#a9aec2',
  cinzaEscuro: '#3b3950',
  esteira: '#2b2938',
  ripa: '#46445a',
  caixa: '#dba468',
  caixaEscura: '#b97f45',
  madeira: '#c48a52',
  pele: '#f1c29a',
  macacao: '#2f6fc4',
  cobre: '#c8742c',
  laranja: '#f08c1a',
  ok: '#2fd16a',
  defeito: '#ff4040',
  livre: '#ffc23a',
  tela: '#7fd6ff',
}

// Geometria da linha (eixo X = sentido da linha)
export const ESPACO_POSTOS = 7
export const ALTURA_ESTEIRA = 0.9        // topo da esteira
export const ALTURA_MOTOR = 1.38         // centro do motor sobre a esteira

export const xDoPosto = (indice, total) => (indice - (total - 1) / 2) * ESPACO_POSTOS
export const inicioDaLinha = (total) => xDoPosto(0, total) - 6
export const fimDaLinha = (total) => xDoPosto(total - 1, total) + 6
