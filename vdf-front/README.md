# VDF Front — linha de produção em 3D

Site em **React + Three.js** (`@react-three/fiber` e `drei`) que mostra a linha de montagem de motores em 3D, com os dados ao vivo da **vdf-api**.

## Como executar
1. Suba o MySQL e a API (veja `vdf-api/README.md`). A API precisa estar em http://localhost:8081.
2. Nesta pasta:
   - `npm install` (só na primeira vez)
   - `npm run dev` → http://localhost:5173
3. Opcional: rode o `vdf-simulador` para a linha ter movimento.

Para usar outra URL da API, crie um `.env` (veja `.env.example`) com `VITE_API_URL=...`.

## O que tem na tela
- **Linha 3D**: os 4 postos com a máquina de cada tipo (prensa, CNC, robô com bobinadeira, pórtico de teste), operadores trabalhando, motores andando na esteira, torre de sinal (verde = ok, vermelho piscando = defeito em aberto, amarelo = posto livre), paletes de saída que enchem conforme a meta do turno.
- **Clique num posto** (ou nas etiquetas, nos atalhos de baixo ou nas teclas `1`–`9`) para abrir o painel com:
  - **Agora**: motor atual e há quanto tempo está no posto, operador (matrícula, função, turno), caminho do motor por todos os postos e os defeitos dele.
  - **Histórico**: motores que passaram, tempo médio no posto, defeitos, taxa de defeito, problemas por tipo e os últimos defeitos (com motor, quem registrou, quem sanou e a solução).
  - **Sensores**: última leitura da máquina (temperatura, vibração, consumo, rpm, eficiência, qualidade).
- **Indicadores do turno** (à esquerda):
  - **Meta do turno**: aprovados × meta, quantos faltam, marcador de "esperado até agora", ritmo por hora e previsão no fim do turno. A meta é editável ("Alterar meta") e fica salva no navegador.
  - **Produção do turno**: produzidos, aprovados de 1ª (sem nenhum defeito), **retrabalhos** (defeitos sanados no turno), **em retrabalho** (motores na linha com defeito em aberto), reprovados e defeitos registrados.
  - **Aprovados por hora**, com a linha do ritmo necessário para a meta.
  - **Linha · todos os turnos**: total produzido, taxa de aprovação, tempo médio de linha.
- **Acontecendo na linha**: entradas, avanços, saídas (aprovado/reprovado), defeitos e defeitos sanados, conforme acontecem.

## Navegação
| Ação | Vista aérea | Caminhar |
| :--- | :--- | :--- |
| Girar / olhar | arrastar | arrastar |
| Mover | botão direito | — |
| Zoom | scroll | — |
| Andar | `W A S D` / setas (`Shift` corre) | `W A S D` / setas (`Shift` corre) |

"Visão geral" volta a câmera para a linha inteira; `Esc` fecha o painel do posto.

## Estrutura
```
src/
  api.js            chamadas à API, polling, meta e eventos da linha
  formato.js        formatação de números, horas e durações
  App.jsx           junta a cena 3D e os painéis
  scene/            cena 3D (Fabrica, Posto, Maquinas, Motores, Cenario, Navegacao, Pecas)
  ui/               painéis (Topo, Indicadores, PainelPosto, Rodape)
```

Endpoints usados: `/linha`, `/resumo`, `/resumo/turno`, `/postos/{id}/resumo`, `/passagens/motor/{id}`, `/defeitos/motor/{id}`, `/operadores/{id}`, `/motores/{id}`, `/registros-producao/posto/{id}/ultima`.
