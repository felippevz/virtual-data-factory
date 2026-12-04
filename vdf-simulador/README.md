# VDF Simulador

Programa em Python que simula a linha de produção conversando com a **vdf-api**:

- coloca **motores novos** no primeiro posto (número de série seguindo a sequência `MTR-AAAA-NNNNNN`);
- avança cada motor para o **próximo posto** quando ele fica livre, com um operador do turno;
- tira o motor do **último posto**, e a API o finaliza como `APROVADO` ou `REPROVADO`;
- tem o botão **⚠ Enviar erro**, que registra um defeito em um motor que está na linha (escolhido na lista ou aleatório).

Mostra a linha ao vivo (verde = ok, vermelho = defeito em aberto, cinza = posto livre), o resumo geral e um log dos eventos.

## Como executar
Precisa de **Python 3.10+** (o Tkinter já vem no instalador do Windows). Não há dependências para instalar.

1. Suba o MySQL e a API (veja `vdf-api/README.md`). A API precisa estar em http://localhost:8081.
2. Nesta pasta: `python simulador.py`
3. Clique em **▶ Iniciar**. Use **Passo único** para avançar um tique por vez.

Na janela dá para mudar a URL da API, o intervalo entre os tiques (padrão 2 s, é só de quanto em quanto tempo a linha é verificada) e quanto tempo cada motor fica em um posto (padrão: sorteado entre 8 e 12 s, ~10 s por posto).

## Como funciona
- A cada tique, a linha é percorrida do último posto para o primeiro, para ir liberando espaço (RN03/RN04).
- Todas as regras ficam na API: o simulador só chama `POST /motores`, `POST /passagens`, `POST /passagens/{id}/saida` e `POST /defeitos`. Se alguma regra recusar, a mensagem aparece no log.
- O erro é registrado pelo operador responsável pela passagem (RN28). Motor que sai do último posto com defeito em aberto é finalizado como `REPROVADO` (RN12).
- **Turnos:** o simulador mantém aberto o turno de trabalho do relógio (Manhã 06–14h, Tarde 14–22h, Noite 22–06h). Se o turno em andamento for outro (por exemplo, o da noite de 15/05 dos dados de exemplo), ele é encerrado e o turno atual é aberto.
- Tudo o que o simulador faz fica gravado no banco `vdf`. Para voltar aos dados de exemplo: `docker compose down -v` e `docker compose up -d` na pasta `vdf-api`.
