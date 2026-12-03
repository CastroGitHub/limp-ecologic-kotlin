import json
import math
from getpass import getpass
from urllib.error import HTTPError, URLError
from urllib.request import Request, urlopen

import paho.mqtt.client as mqtt


API = "http://localhost:8080"
SERVIDOR = "test.mosquitto.org"
TOPICO = "limp-ecologic/demo-83c6e24b/ambiente"


def enviar_json(caminho, dados, token=None):
    headers = {"Content-Type": "application/json"}

    if token:
        headers["Authorization"] = f"Bearer {token}"

    pedido = Request(
        API + caminho,
        data=json.dumps(dados).encode("utf-8"),
        headers=headers,
        method="POST",
    )

    with urlopen(pedido, timeout=5) as resposta:
        return resposta.status, resposta.read()


def iniciar():
    email = input("E-mail do Limp Ecologic: ").strip()
    senha = getpass("Senha do Limp Ecologic: ")

    try:
        _, resposta = enviar_json(
            "/api/auth/signin", {"email": email, "senha": senha}
        )
        token = json.loads(resposta)["token"]
    except HTTPError as erro:
        print(f"Login recusado pelo Spring Boot: HTTP {erro.code}.")
        return
    except (URLError, TimeoutError):
        print("Não consegui acessar o Spring Boot em localhost:8080.")
        return
    except (ValueError, KeyError, TypeError):
        print("O Spring Boot respondeu ao login sem um token válido.")
        return

    def ao_conectar(cliente, dados_usuario, flags, motivo, propriedades):
        if motivo.is_failure:
            print(f"Conexão MQTT recusada: {motivo}")
            return

        cliente.subscribe(TOPICO)
        print("Conectado. Aguardando leituras do Wokwi...")

    def ao_receber(cliente, dados_usuario, mensagem):
        try:
            dados = json.loads(mensagem.payload)
            temperatura = dados["temperatura"]
            umidade = dados["umidade"]

            if (
                type(temperatura) not in (int, float)
                or type(umidade) not in (int, float)
                or not math.isfinite(temperatura)
                or not math.isfinite(umidade)
                or not 0 <= umidade <= 100
            ):
                raise ValueError()
        except (ValueError, KeyError, TypeError, OverflowError):
            print("Leitura inválida ignorada.")
            return

        try:
            codigo, _ = enviar_json(
                "/api/ambiente/leituras",
                {"temperatura": temperatura, "umidade": umidade},
                token,
            )
            print(f"HTTP {codigo} | {temperatura} °C | {umidade}%")
        except HTTPError as erro:
            print(f"O Spring Boot rejeitou a leitura: HTTP {erro.code}.")
            if erro.code in (401, 403):
                print("Execute a ponte novamente para fazer um novo login.")
                cliente.disconnect()
        except (URLError, TimeoutError):
            print("Spring Boot indisponível. Vou tentar na próxima leitura.")

    cliente = mqtt.Client(mqtt.CallbackAPIVersion.VERSION2)
    cliente.on_connect = ao_conectar
    cliente.on_message = ao_receber
    cliente.connect_async(SERVIDOR, 1883, keepalive=30)
    print("Conectando ao servidor MQTT de teste...")

    try:
        cliente.loop_forever(retry_first_connection=True)
    except KeyboardInterrupt:
        print("\nPonte encerrada.")
    finally:
        cliente.disconnect()


if __name__ == "__main__":
    iniciar()