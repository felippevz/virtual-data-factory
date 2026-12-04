# Virtual Data Factory (VDF)

Sistema de controle de uma **linha de montagem de motores elétricos**: acompanha em tempo real cada posto da linha, o motor que está em cada um, o operador responsável, os defeitos e o resumo de produção do turno.

Projeto Integrador · SENAI Armando de Arruda Pereira · Análise e Desenvolvimento de Sistemas (ADS) 2026.2 · Turma A
Equipe: Felippe Vaz Pereira, Miguel Santana Dias, Fabio Silva e Adrian Candido Rodrigues.

## Partes do projeto
| Pasta | O que é | Tecnologias |
| :--- | :--- | :--- |
| [`vdf-api`](vdf-api) | API REST com as regras de negócio da linha (postos, motores, passagens, defeitos, turnos, sensores) | Java 21, Spring Boot 4, Spring Data JPA, MySQL |
| [`vdf-front`](vdf-front) | Painel web com a linha em 3D, indicadores do turno e detalhes de cada posto | React, Three.js (React Three Fiber), Vite |
| [`vdf-simulador`](vdf-simulador) | Simulador que coloca motores na linha, avança os postos e envia defeitos | Python (Tkinter) |
| [`docs`](docs) | Regras de negócio, modelo de dados, script do banco e manual de utilização | PDF, SQL |

## Como rodar
1. **Banco**: MySQL na AWS (RDS) ou local com Docker (`docker compose up -d` em `vdf-api`). O script `vdf_db_v3.sql` cria o banco `vdf` com dados de exemplo. Veja [`vdf-api/README.md`](vdf-api/README.md).
2. **API**: em `vdf-api`, `./mvnw spring-boot:run` → http://localhost:8081
3. **Painel**: em `vdf-front`, `npm install` e `npm run dev` → http://localhost:5173
4. **Simulador** (opcional): em `vdf-simulador`, `python simulador.py`

## Documentação
- [Regras de negócio](docs/Regras_de_Negocio_VDT.pdf)
- [Manual de utilização do painel](docs/Manual_de_Utilizacao_VDF.pdf)
- [Modelo de dados](docs/modelo_dados.png)
