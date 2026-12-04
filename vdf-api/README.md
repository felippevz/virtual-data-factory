# VDF API (Virtual Data Factory)

API RESTful em **Spring Boot 4.1.2** (Java 21, Maven, Spring Data JPA, MySQL 8.4) para controle da linha de produção de motores. Sem segurança.

## Como executar
A conexão com o banco fica em `src/main/resources/`:
- `banco.properties`: endereço, usuário e senha reais do **MySQL na AWS** (RDS `Banco-VDF-PI`, banco `vdf`). **Não vai para o GitHub.** Para criar o seu, copie `banco.exemplo.properties` para `banco.properties` e preencha.
- Sem `banco.properties`, a API usa o MySQL local do Docker (`localhost:3306/vdf`, `root` / `root`).
- Qualquer valor também pode vir das variáveis de ambiente `DB_URL`, `DB_USER` e `DB_PASSWORD`.

1. Banco:
   - **AWS**: execute o `vdf_db_v3.sql` uma vez no RDS (cria o banco `vdf` com dados de exemplo). O Security Group do RDS precisa liberar a porta 3306 para o IP de quem roda a API.
   - **Local (Docker)**: `docker compose up -d` nesta pasta (container `vdf-mysql`; na primeira subida ele executa o `vdf_db_v3.sql`).
     Para recriar o banco local do zero: `docker compose down -v` e depois `docker compose up -d`.
2. Rode a API: `./mvnw spring-boot:run` (ou `VdfApiApplication` no IntelliJ) → http://localhost:8081
   - A porta é 8081 porque a 8080 já está em uso nesta máquina.

## Modelo
```
turno ──< turno_trabalho ──< passagem_posto >── motor
  │                              │    │
  └──< operador ─────────────────┘    └──< defeito >── tipo_defeito
          └─────────────────────────────────┘ (quem registrou / quem sanou)
maquina_tipo ──< posto_trabalho ──< passagem_posto / registro_producao (sensores)
```
- **passagem_posto**: um motor em um posto — quem trabalhou (`operador`), em qual turno de trabalho, entrada e saída. `dataSaida = null` = o motor está no posto agora.
- **defeito**: ligado à passagem (motor + posto), ao operador que registrou e ao operador que sanou. O motor segue na linha; `dataResolucao = null` = defeito em aberto.
- **turno_trabalho**: cada turno que aconteceu de fato (dia + turno). `fim = null` = em andamento.

## Endpoints CRUD
`GET /x`, `GET /x/{id}`, `POST /x`, `PUT /x/{id}`, `DELETE /x/{id}`

O `PUT` altera só os campos enviados: campo ausente ou `null` mantém o valor atual.

| Recurso | Endpoint |
| :--- | :--- |
| Tipos de máquina | `/maquinas-tipo` |
| Turnos | `/turnos` |
| Turnos de trabalho | `/turnos-trabalho` |
| Operadores | `/operadores` |
| Postos de trabalho (na ordem da linha) | `/postos` |
| Motores | `/motores` |
| Passagens pelos postos | `/passagens` |
| Tipos de defeito | `/tipos-defeito` |
| Defeitos | `/defeitos` |
| Status de produção | `/status-producao` |
| Registros de sensores | `/registros-producao` |

## Telas do site (prontas para uso)
| Tela | Endpoint |
| :--- | :--- |
| **Linha ao vivo**: todos os postos (inclusive livres), motor, operador, minutos no posto e defeitos em aberto | `GET /linha` |
| **Resumo geral**: motores por status, taxa de aprovação, tempo médio de linha, defeitos em aberto | `GET /resumo` |
| **Resumo do posto**: motores que passaram, defeitos (total, em aberto, por tipo), taxa de defeito, tempo médio e lista de defeitos | `GET /postos/{id}/resumo` |
| **Turno em andamento**: produzidos, aprovados (de 1ª e após retrabalho), reprovados, retrabalhos (defeitos sanados), em retrabalho (motores na linha com defeito em aberto), ritmo/h, previsão de aprovados no fim do turno e aprovados por hora | `GET /resumo/turno` |
| **Sensores**: última leitura da máquina do posto | `GET /registros-producao/posto/{id}/ultima` |

Taxas vêm em %, tempos em minutos.

## Fluxo da linha (ações)
| Ação | Endpoint |
| :--- | :--- |
| Cadastrar motor (entra como `EM_PRODUCAO`) | `POST /motores` |
| Entrada do motor em um posto (fecha a passagem do posto anterior) | `POST /passagens` |
| Saída do último posto (finaliza: `APROVADO` / `REPROVADO`) | `POST /passagens/{id}/saida` |
| Registrar defeito | `POST /defeitos` |
| Sanar defeito | `POST /defeitos/{id}/sanar` |
| Encerrar turno de trabalho / abrir o próximo | `PUT /turnos-trabalho/{id}` com `fim`, depois `POST /turnos-trabalho` |
| Inativar operador | `PUT /operadores/{id}` com `{"ativo": false}` |

## Outras consultas
| Consulta | Endpoint |
| :--- | :--- |
| Passagens abertas (só postos ocupados) | `GET /passagens/atuais` |
| Motores que passaram no posto | `GET /passagens/posto/{idPosto}` |
| Problemas do posto e em quais motores | `GET /defeitos/posto/{idPosto}` |
| Quem fez o motor (caminho na linha) | `GET /passagens/motor/{idMotor}` |
| Defeitos de um motor | `GET /defeitos/motor/{idMotor}` |
| Motores trabalhados por um operador | `GET /passagens/operador/{idOperador}` |
| Defeitos em aberto (não sanados) | `GET /defeitos/abertos` |
| Defeitos registrados / sanados por um operador | `GET /defeitos/registrados-por/{id}`, `GET /defeitos/sanados-por/{id}` |
| Turno em andamento (404 se nenhum) | `GET /turnos-trabalho/atual` |
| Passagens / defeitos de um turno | `GET /passagens/turno-trabalho/{id}`, `GET /defeitos/turno-trabalho/{id}` |
| Motores por status | `GET /motores/status/{EM_PRODUCAO\|APROVADO\|REPROVADO}` |
| Sensores de um posto | `GET /registros-producao/posto/{idPosto}` |

## Regras de negócio na API
Regras de negócio completas: `Regras_de_Negocio_VDT.pdf` (o PDF ainda usa o nome antigo "VDT", e a coluna "Garantia" ainda marca como "A implementar" regras que agora a API valida).

Uma regra violada responde **400** com `{"erro": "RNxx: ..."}`. Registro inexistente responde **404** (RN38); exclusão de registro com dependentes, ou valor repetido, responde **409** (RN37).

| Regra | Onde |
| :--- | :--- |
| RN03 um motor por posto; RN07 postos na ordem, sem pular; RN09 a entrada fecha a passagem anterior no mesmo horário; RN14 motor finalizado não volta à linha | `POST /passagens` |
| RN06 motor novo `EM_PRODUCAO`, data de entrada = entrada no 1º posto | `POST /motores`, `POST /passagens` |
| RN11, RN12, RN33 saída do último posto define data de saída e status (`REPROVADO` se algum defeito não foi sanado até a saída) | `POST /passagens/{id}/saida` |
| RN17 só um turno de trabalho em andamento | `POST`/`PUT /turnos-trabalho` |
| RN18 passagem fica no turno em andamento (preenchido automaticamente) | `POST /passagens` |
| RN20 operador do turno; RN23 só `OPERADOR` opera posto; RN24 operador inativo bloqueado | `POST /passagens`, defeitos |
| RN27 defeito dentro da passagem; RN28 registra o operador da passagem ou um inspetor do turno | `POST /defeitos` |
| RN31 sanar exige quem, quando e solução; RN32 só quem é do turno em andamento | `POST /defeitos/{id}/sanar` |
| RN35 id da leitura informado e único; RN36 turno da leitura = horário (preenchido se não vier) | `POST /registros-producao` |

Datas não informadas usam o horário atual. Status e data de saída do motor não mudam pelo `PUT` (só pela saída do último posto).

## Exemplos de JSON
Cadastrar um motor (`POST /motores`):
```json
{ "numeroSerie": "MTR-2026-000361" }
```
Entrada do motor no próximo posto (`POST /passagens`; `dataEntrada` é opcional, o turno de trabalho é o em andamento):
```json
{
  "motor": {"id": 361},
  "posto": {"id": 1},
  "operador": {"id": 9},
  "dataEntrada": "2026-05-16T03:40:00"
}
```
Saída do último posto (`POST /passagens/{id}/saida`; corpo opcional):
```json
{ "dataSaida": "2026-05-16T04:05:00" }
```
Registrar um defeito (`POST /defeitos`; `dataHora` opcional):
```json
{
  "passagem": {"id": 1434},
  "tipoDefeito": {"id": 3},
  "operadorRegistro": {"id": 15},
  "observacao": "Eixo 0,2 mm acima"
}
```
Sanar o defeito (`POST /defeitos/{id}/sanar`; `dataResolucao` opcional):
```json
{
  "operadorResolucao": {"id": 10},
  "solucao": "Eixo retificado dentro da tolerância"
}
```
> `registros-producao` não tem AUTO_INCREMENT: informe o `id` no POST.
