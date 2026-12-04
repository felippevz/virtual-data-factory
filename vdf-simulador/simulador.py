"""
Simulador da linha de produção VDF.

Fica conversando com a vdf-api: coloca motores novos na linha, avança os motores
de posto em posto, tira do último posto (o que finaliza o motor como APROVADO ou
REPROVADO) e tem um botão para enviar um erro (defeito) a um motor que está na linha.

Só usa a biblioteca padrão do Python (tkinter + urllib). Execute: python simulador.py

O simulador não acessa o banco: ele chama a vdf-api, e a API grava no MySQL (RDS na AWS).
O endereço da API vem, nesta ordem, de: argumento (python simulador.py http://IP:8081),
variável de ambiente VDF_API_URL, arquivo .env desta pasta ou http://localhost:8081.
"""

import json
import os
import random
import sys
import re
import urllib.error
import urllib.request
from datetime import datetime, time, timedelta
import tkinter as tk
from tkinter import scrolledtext, ttk

API_LOCAL = "http://localhost:8081"


def endereco_api():
    """Endereço da vdf-api: argumento > VDF_API_URL > .env desta pasta > localhost."""
    if len(sys.argv) > 1:
        return sys.argv[1]
    if os.environ.get("VDF_API_URL"):
        return os.environ["VDF_API_URL"]
    arquivo = os.path.join(os.path.dirname(os.path.abspath(__file__)), ".env")
    if os.path.exists(arquivo):
        with open(arquivo, encoding="utf-8") as env:
            for linha in env:
                chave, _, valor = linha.strip().partition("=")
                if chave.strip() == "VDF_API_URL" and valor.strip():
                    return valor.strip().strip('"').strip("'")
    return API_LOCAL


API_PADRAO = endereco_api()


# ---------------------------------------------------------------------------
# Comunicação com a API
# ---------------------------------------------------------------------------

class ErroApi(Exception):
    """Erro devolvido pela API (status HTTP + mensagem) ou API fora do ar (status 0)."""

    def __init__(self, status, mensagem):
        super().__init__(mensagem)
        self.status = status
        self.mensagem = mensagem


class Api:
    def __init__(self, url):
        self.url = url.rstrip("/")

    def chamar(self, metodo, caminho, corpo=None):
        dados = None if corpo is None else json.dumps(corpo).encode("utf-8")
        requisicao = urllib.request.Request(self.url + caminho, data=dados, method=metodo,
                                            headers={"Content-Type": "application/json"})
        try:
            with urllib.request.urlopen(requisicao, timeout=5) as resposta:
                texto = resposta.read().decode("utf-8")
                return json.loads(texto) if texto else None
        except urllib.error.HTTPError as erro:
            texto = erro.read().decode("utf-8", "replace")
            try:
                mensagem = json.loads(texto).get("erro", texto)
            except ValueError:
                mensagem = texto
            raise ErroApi(erro.code, mensagem) from None
        except (urllib.error.URLError, OSError):
            raise ErroApi(0, f"API fora do ar em {self.url}") from None

    def get(self, caminho):
        return self.chamar("GET", caminho)

    def post(self, caminho, corpo=None):
        return self.chamar("POST", caminho, {} if corpo is None else corpo)

    def put(self, caminho, corpo):
        return self.chamar("PUT", caminho, corpo)


def iso(momento):
    """Data/hora no formato que a API espera: 2026-05-16T03:40:00"""
    return momento.strftime("%Y-%m-%dT%H:%M:%S")


# ---------------------------------------------------------------------------
# Lógica da simulação (não depende da janela)
# ---------------------------------------------------------------------------

class Simulador:

    def __init__(self, api, log=print):
        self.api = api
        self.log = log
        self.tempo_min = 8            # segundos mínimos que um motor fica em cada posto
        self.tempo_max = 12           # segundos máximos (média de ~10 s por posto)
        self.chance_novo_motor = 0.8  # chance de entrar um motor novo quando o 1º posto está livre
        self._tempo_no_posto = {}     # idPassagem -> segundos sorteados para aquela passagem
        self._proximo_numero = None   # próximo número de série

    # Um "tique" da linha: do último posto para o primeiro, para ir liberando espaço
    def passo(self):
        turno_trabalho = self.garantir_turno()
        operadores = self.operadores_do_turno(turno_trabalho)
        linha = self.api.get("/linha")
        agora = datetime.now()
        ultimo = len(linha) - 1

        for i in range(ultimo, -1, -1):
            posto = linha[i]
            if posto["livre"] or not self.terminou_no_posto(posto, agora):
                continue
            try:
                if i == ultimo:
                    # Saída do último posto: a API finaliza o motor
                    passagem = self.api.post(f"/passagens/{posto['idPassagem']}/saida")
                    self.log(f"✔ {posto['numeroSerie']} saiu da linha: {passagem['motor']['status']}")
                    posto["livre"] = True
                elif linha[i + 1]["livre"]:
                    proximo = linha[i + 1]
                    operador = self.entrar(posto["idMotor"], proximo["idPosto"], operadores)
                    self.log(f"→ {posto['numeroSerie']} foi para {proximo['posto']} ({operador})")
                    proximo["livre"] = False
                    posto["livre"] = True
            except ErroApi as erro:
                self.log(f"Erro ao mover {posto['numeroSerie']}: {erro.mensagem}")

        if linha and linha[0]["livre"] and random.random() < self.chance_novo_motor:
            try:
                motor = self.api.post("/motores", {"numeroSerie": self.novo_numero_serie()})
                operador = self.entrar(motor["id"], linha[0]["idPosto"], operadores)
                self.log(f"＋ Novo motor {motor['numeroSerie']} entrou em {linha[0]['posto']} ({operador})")
            except ErroApi as erro:
                self.log(f"Erro ao colocar motor novo: {erro.mensagem}")

    def terminou_no_posto(self, posto, agora):
        segundos = self._tempo_no_posto.setdefault(
            posto["idPassagem"], random.uniform(self.tempo_min, self.tempo_max))
        entrada = datetime.fromisoformat(posto["dataEntrada"])
        return (agora - entrada).total_seconds() >= segundos

    def entrar(self, id_motor, id_posto, operadores):
        if not operadores:
            raise ErroApi(0, "nenhum operador ativo no turno em andamento")
        operador = random.choice(operadores)
        self.api.post("/passagens", {
            "motor": {"id": id_motor},
            "posto": {"id": id_posto},
            "operador": {"id": operador["id"]},
        })
        return operador["nome"]

    def operadores_do_turno(self, turno_trabalho):
        return [o for o in self.api.get("/operadores")
                if o["ativo"] and o["funcao"] == "OPERADOR"
                and o["turno"]["id"] == turno_trabalho["turno"]["id"]]

    # Mantém aberto o turno de trabalho que corresponde ao relógio (Manhã, Tarde ou Noite)
    def garantir_turno(self):
        agora = datetime.now().replace(microsecond=0)
        turno, data_turno = self.turno_do_relogio(self.api.get("/turnos"), agora)

        try:
            atual = self.api.get("/turnos-trabalho/atual")
        except ErroApi as erro:
            if erro.status != 404:
                raise
            atual = None

        if atual and atual["turno"]["id"] == turno["id"] and atual["data"] == data_turno.isoformat():
            return atual

        if atual:
            self.api.put(f"/turnos-trabalho/{atual['id']}", {"fim": iso(agora)})
            self.log(f"Turno {atual['turno']['descricao']} de {atual['data']} encerrado")

        inicio = datetime.combine(data_turno, time.fromisoformat(turno["horaInicio"]))
        novo = self.api.post("/turnos-trabalho", {
            "turno": {"id": turno["id"]},
            "data": data_turno.isoformat(),
            "inicio": iso(inicio),
        })
        self.log(f"Turno {turno['descricao']} de {data_turno.isoformat()} iniciado")
        return novo

    @staticmethod
    def turno_do_relogio(turnos, agora):
        hora = agora.time()
        for turno in turnos:
            inicio = time.fromisoformat(turno["horaInicio"])
            fim = time.fromisoformat(turno["horaFim"])
            if inicio < fim:
                if inicio <= hora < fim:
                    return turno, agora.date()
            elif hora >= inicio:
                return turno, agora.date()
            elif hora < fim:
                # Depois da meia-noite: o turno da noite pertence ao dia em que começou (RN16)
                return turno, agora.date() - timedelta(days=1)
        raise ErroApi(0, f"nenhum turno cobre o horário {hora}")

    def novo_numero_serie(self):
        if self._proximo_numero is None:
            numeros = []
            for motor in self.api.get("/motores"):
                encontrado = re.fullmatch(r"MTR-\d{4}-(\d+)", motor["numeroSerie"])
                if encontrado:
                    numeros.append(int(encontrado.group(1)))
            self._proximo_numero = max(numeros, default=0) + 1

        numero = f"MTR-{datetime.now().year}-{self._proximo_numero:06d}"
        self._proximo_numero += 1
        return numero

    # Botão "Enviar erro": registra um defeito em um motor que está na linha.
    # Quem registra é o operador responsável pela passagem (RN28).
    def enviar_erro(self, id_motor=None, id_tipo=None, observacao=""):
        na_linha = [p for p in self.api.get("/linha") if not p["livre"]]
        if id_motor is not None:
            na_linha = [p for p in na_linha if p["idMotor"] == id_motor]
        if not na_linha:
            raise ErroApi(0, "o motor escolhido não está na linha" if id_motor else "nenhum motor na linha")

        alvo = random.choice(na_linha)
        if id_tipo is None:
            id_tipo = random.choice(self.api.get("/tipos-defeito"))["id"]

        defeito = self.api.post("/defeitos", {
            "passagem": {"id": alvo["idPassagem"]},
            "tipoDefeito": {"id": id_tipo},
            "operadorRegistro": {"id": alvo["idOperador"]},
            "observacao": observacao or "Enviado pelo simulador",
        })
        self.log(f"⚠ Erro \"{defeito['tipoDefeito']['descricao']}\" no motor {alvo['numeroSerie']} "
                 f"({alvo['posto']})")
        return defeito


# ---------------------------------------------------------------------------
# Janela
# ---------------------------------------------------------------------------

def formatar_duracao(segundos):
    segundos = max(0, int(segundos))
    dias, resto = divmod(segundos, 86400)
    horas, resto = divmod(resto, 3600)
    minutos, segundos = divmod(resto, 60)
    if dias:
        return f"{dias} d {horas} h"
    if horas:
        return f"{horas} h {minutos} min"
    return f"{minutos}:{segundos:02d}"


class App(tk.Tk):
    CORES = {"livre": "#e5e7eb", "ok": "#d1fae5", "defeito": "#fecaca"}

    def __init__(self, url=API_PADRAO):
        super().__init__()
        self.title("Simulador da linha VDF")
        self.geometry("1000x680")
        self.minsize(820, 560)

        self.rodando = False
        self.url = tk.StringVar(value=url)
        self.intervalo = tk.IntVar(value=2)
        self.tempo_min = tk.IntVar(value=8)
        self.tempo_max = tk.IntVar(value=12)
        self.motor_escolhido = tk.StringVar(value="Aleatório")
        self.tipo_escolhido = tk.StringVar(value="Aleatório")
        self.observacao = tk.StringVar()
        self.resumo = tk.StringVar(value="Conectando à API...")

        self._motores = {}   # texto da lista -> idMotor
        self._tipos = {}     # texto da lista -> idTipoDefeito
        self._cartoes = []   # widgets de cada posto

        self._montar_tela()
        self.sim = Simulador(Api(url), self.log)
        self.after(200, self.ciclo)

    # ---- montagem ----
    def _montar_tela(self):
        controles = ttk.Frame(self, padding=8)
        controles.pack(fill="x")
        ttk.Label(controles, text="API").pack(side="left")
        ttk.Entry(controles, textvariable=self.url, width=34).pack(side="left", padx=(4, 12))
        ttk.Label(controles, text="Intervalo (s)").pack(side="left")
        ttk.Spinbox(controles, from_=1, to=60, textvariable=self.intervalo, width=4).pack(side="left", padx=(4, 12))
        ttk.Label(controles, text="Tempo em cada posto (s)").pack(side="left")
        ttk.Spinbox(controles, from_=0, to=600, textvariable=self.tempo_min, width=4).pack(side="left", padx=4)
        ttk.Label(controles, text="a").pack(side="left")
        ttk.Spinbox(controles, from_=0, to=600, textvariable=self.tempo_max, width=4).pack(side="left", padx=(4, 12))
        self.botao_iniciar = ttk.Button(controles, text="▶ Iniciar", command=self.alternar)
        self.botao_iniciar.pack(side="left")
        ttk.Button(controles, text="Passo único", command=self.passo_unico).pack(side="left", padx=6)

        caixa_linha = ttk.LabelFrame(self, text="Linha ao vivo", padding=8)
        caixa_linha.pack(fill="x", padx=8)
        self.frame_linha = ttk.Frame(caixa_linha)
        self.frame_linha.pack(fill="x")
        ttk.Label(caixa_linha, textvariable=self.resumo, padding=(0, 8, 0, 0)).pack(anchor="w")

        caixa_erro = ttk.LabelFrame(self, text="Enviar erro para um motor na linha", padding=8)
        caixa_erro.pack(fill="x", padx=8, pady=8)
        ttk.Label(caixa_erro, text="Motor").grid(row=0, column=0, sticky="w")
        self.combo_motor = ttk.Combobox(caixa_erro, textvariable=self.motor_escolhido, state="readonly", width=38)
        self.combo_motor.grid(row=0, column=1, padx=(4, 12))
        ttk.Label(caixa_erro, text="Tipo").grid(row=0, column=2, sticky="w")
        self.combo_tipo = ttk.Combobox(caixa_erro, textvariable=self.tipo_escolhido, state="readonly", width=30)
        self.combo_tipo.grid(row=0, column=3, padx=(4, 12))
        ttk.Label(caixa_erro, text="Observação").grid(row=1, column=0, sticky="w", pady=(6, 0))
        ttk.Entry(caixa_erro, textvariable=self.observacao, width=72).grid(
            row=1, column=1, columnspan=3, sticky="we", padx=(4, 12), pady=(6, 0))
        tk.Button(caixa_erro, text="⚠ Enviar erro", bg="#dc2626", fg="white", activebackground="#b91c1c",
                  activeforeground="white", font=("Segoe UI", 10, "bold"), padx=14, pady=6,
                  command=self.enviar_erro).grid(row=0, column=4, rowspan=2, padx=4)

        caixa_log = ttk.LabelFrame(self, text="Eventos", padding=8)
        caixa_log.pack(fill="both", expand=True, padx=8, pady=(0, 8))
        self.texto_log = scrolledtext.ScrolledText(caixa_log, height=10, font=("Consolas", 9), state="disabled")
        self.texto_log.pack(fill="both", expand=True)

    def _montar_cartoes(self, quantidade):
        for cartao in self._cartoes:
            cartao["frame"].destroy()
        self._cartoes = []
        for coluna in range(quantidade):
            self.frame_linha.columnconfigure(coluna, weight=1, uniform="posto")
            frame = tk.Frame(self.frame_linha, bd=1, relief="solid", padx=8, pady=6)
            frame.grid(row=0, column=coluna, sticky="nsew", padx=4)
            rotulos = {}
            for nome, fonte in [("titulo", ("Segoe UI", 10, "bold")), ("maquina", ("Segoe UI", 8)),
                                ("motor", ("Segoe UI", 11, "bold")), ("operador", ("Segoe UI", 9)),
                                ("tempo", ("Segoe UI", 9)), ("defeitos", ("Segoe UI", 9, "bold"))]:
                rotulos[nome] = tk.Label(frame, font=fonte, anchor="w", justify="left")
                rotulos[nome].pack(fill="x")
            self._cartoes.append({"frame": frame, **rotulos})

    # ---- ciclo ----
    def ciclo(self):
        self._aplicar_configuracao()
        if self.rodando:
            try:
                self.sim.passo()
            except ErroApi as erro:
                self.log(f"Erro: {erro.mensagem}")
        self.atualizar_tela()
        self.after(self._numero(self.intervalo, 2, minimo=1) * 1000, self.ciclo)

    def _aplicar_configuracao(self):
        self.sim.api.url = self.url.get().strip().rstrip("/")
        minimo = self._numero(self.tempo_min, 8)
        self.sim.tempo_min = minimo
        self.sim.tempo_max = max(minimo, self._numero(self.tempo_max, 12))

    @staticmethod
    def _numero(variavel, padrao, minimo=0):
        try:
            return max(minimo, int(variavel.get()))
        except (tk.TclError, ValueError):
            return padrao

    def alternar(self):
        self.rodando = not self.rodando
        self.botao_iniciar.config(text="⏸ Pausar" if self.rodando else "▶ Iniciar")
        self.log("Simulação iniciada" if self.rodando else "Simulação pausada")

    def passo_unico(self):
        self._aplicar_configuracao()
        try:
            self.sim.passo()
        except ErroApi as erro:
            self.log(f"Erro: {erro.mensagem}")
        self.atualizar_tela()

    def enviar_erro(self):
        self._aplicar_configuracao()
        try:
            self.sim.enviar_erro(self._motores.get(self.motor_escolhido.get()),
                                 self._tipos.get(self.tipo_escolhido.get()),
                                 self.observacao.get().strip())
            self.observacao.set("")
        except ErroApi as erro:
            self.log(f"Erro ao enviar defeito: {erro.mensagem}")
        self.atualizar_tela()

    # ---- tela ----
    def atualizar_tela(self):
        try:
            linha = self.sim.api.get("/linha")
            resumo = self.sim.api.get("/resumo")
            if not self._tipos:
                self._tipos = {t["descricao"]: t["id"] for t in self.sim.api.get("/tipos-defeito")}
                self.combo_tipo["values"] = ["Aleatório", *self._tipos]
        except ErroApi as erro:
            self.resumo.set(f"⛔ {erro.mensagem}")
            return

        if len(self._cartoes) != len(linha):
            self._montar_cartoes(len(linha))

        agora = datetime.now()
        for posto, cartao in zip(linha, self._cartoes):
            if posto["livre"]:
                cor = self.CORES["livre"]
                textos = {"motor": "— livre —", "operador": "", "tempo": "", "defeitos": ""}
            else:
                cor = self.CORES["defeito" if posto["temDefeitoEmAberto"] else "ok"]
                segundos = (agora - datetime.fromisoformat(posto["dataEntrada"])).total_seconds()
                textos = {
                    "motor": posto["numeroSerie"],
                    "operador": f"Operador: {posto['operador']}",
                    "tempo": f"No posto há {formatar_duracao(segundos)}",
                    "defeitos": (f"⚠ {posto['defeitosEmAberto']} defeito(s) em aberto"
                                 if posto["temDefeitoEmAberto"] else "Sem defeitos em aberto"),
                }
            textos["titulo"] = f"{posto['ordem']}. {posto['posto']}"
            textos["maquina"] = posto["maquinaTipo"]
            cartao["frame"].config(bg=cor)
            for nome, texto in textos.items():
                cartao[nome].config(text=texto, bg=cor)

        self._motores = {f"{p['numeroSerie']} — {p['posto']}": p["idMotor"] for p in linha if not p["livre"]}
        self.combo_motor["values"] = ["Aleatório", *self._motores]
        if self.motor_escolhido.get() not in self._motores:
            self.motor_escolhido.set("Aleatório")

        taxa = "-" if resumo["taxaAprovacaoPct"] is None else f"{resumo['taxaAprovacaoPct']}%"
        tempo = "-" if resumo["tempoMedioLinhaMin"] is None else f"{resumo['tempoMedioLinhaMin']} min"
        self.resumo.set(
            f"Em produção: {resumo['emProducao']}    Aprovados: {resumo['aprovados']}    "
            f"Reprovados: {resumo['reprovados']}    Taxa de aprovação: {taxa}    "
            f"Tempo médio de linha: {tempo}    Defeitos em aberto na linha: {resumo['defeitosEmAbertoNaLinha']}")

    def log(self, mensagem):
        self.texto_log.config(state="normal")
        self.texto_log.insert("end", f"[{datetime.now():%H:%M:%S}] {mensagem}\n")
        self.texto_log.see("end")
        self.texto_log.config(state="disabled")


if __name__ == "__main__":
    App().mainloop()
