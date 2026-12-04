# Limp Ecologic

Sistema de gestão para uma empresa de higienização de estofados. Reúne o cadastro de clientes, a organização de agendamentos e o acompanhamento da temperatura e da umidade do ambiente de secagem.

**Integrante:** Gabriel de Castro Silva  
**Instituição:** Fatec Itaquera — Desenvolvimento de Software Multiplataforma (DSM)  
**Repositório:** [CastroGitHub/limp-ecologic-kotlin](https://github.com/CastroGitHub/limp-ecologic-kotlin)

## Funcionalidades

- **Acesso:** cadastro de usuários, login e autenticação com JWT.
- **Clientes:** cadastrar, listar, buscar, consultar detalhes, editar e excluir.
- **Agendamentos:** cadastrar, consultar pelo calendário, editar, concluir, desfazer a conclusão e excluir.
- **Ambiente de secagem:** consultar a última leitura de temperatura e umidade. A tela consulta a API a cada cinco segundos enquanto estiver aberta.

Os formulários de clientes e agendamentos enviam dados à API REST. O backend valida as operações e usa o MySQL para persistir usuários, clientes e agendamentos. A última medição ambiental fica em memória e é perdida ao reiniciar o backend.

## Arquitetura e tecnologias

| Componente | Responsabilidade |
| --- | --- |
| Interface | Kotlin Multiplatform e Compose Multiplatform compartilham as telas entre Web, Desktop e Android. O Ktor Client comunica-se com a API. |
| Backend | Kotlin, Spring Boot e Spring Security oferecem a API REST, as regras de negócio e a autenticação JWT. |
| Banco de dados | Spring Data JPA e MySQL persistem os dados da aplicação. |
| Monitoramento | Um ESP32 envia leituras por MQTT. Uma ponte em Python encaminha os dados ao backend local. |

### Estrutura do repositório

| Caminho | Conteúdo |
| --- | --- |
| `backend/` | API Spring Boot, autenticação, persistência e documentação OpenAPI. |
| `frontend/shared/` | Telas, navegação e acesso à API compartilhados. |
| `frontend/webApp/` | Aplicação Web, com alvos JavaScript e WebAssembly. |
| `frontend/desktopApp/` | Aplicação Desktop. |
| `frontend/androidApp/` | Aplicação Android. |
| `frontend/iosApp/` | Estrutura do alvo iOS. |
| `ponte_wokwi.py` | Ponte entre as mensagens MQTT e a API. |

## Como executar no Windows

### 1. Prepare o ambiente

Use Git, JDK 17, IntelliJ IDEA e MySQL Server. O Gradle Wrapper já vem no projeto. Para compilar para Android, instale também o Android SDK com a plataforma definida no projeto. O Python é necessário para executar a ponte IoT.

```powershell
git clone https://github.com/CastroGitHub/limp-ecologic-kotlin.git
cd limp-ecologic-kotlin
```

### 2. Inicie o backend

Inicie o MySQL Server e crie o banco:

```sql
CREATE DATABASE IF NOT EXISTS le_kotlin;
```

A configuração padrão usa `localhost:3306` e o usuário MySQL `root`. Defina `DB_PASSWORD` com a senha desse usuário e `JWT_SECRET` com uma chave aleatória em Base64. Para gerar a chave no PowerShell:

```powershell
$jwtBytes = New-Object byte[] 32
$jwtRng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$jwtRng.GetBytes($jwtBytes)
$jwtRng.Dispose()
$env:JWT_SECRET = [Convert]::ToBase64String($jwtBytes)
```

Configure `DB_PASSWORD` na mesma sessão do PowerShell ou na configuração **Run** da classe `BackendApplication` no IntelliJ. Se rodar pelo IntelliJ, configure também `JWT_SECRET` nessa configuração. Mantenha as credenciais fora do repositório.

Pelo PowerShell, a partir da raiz:

```powershell
cd backend
.\gradlew.bat bootRun
```

A API fica em [localhost:8080](http://localhost:8080) e a documentação interativa em [Swagger UI](http://localhost:8080/swagger-ui.html). Para usar rotas protegidas, obtenha um token em `POST /api/auth/signin` e envie o cabeçalho `Authorization: Bearer <token>`.

### 3. Abra o frontend

Com o backend rodando, abra **outro PowerShell** na pasta `frontend`:

| Plataforma | Comando |
| --- | --- |
| Web | `.\gradlew.bat :webApp:jsBrowserDevelopmentRun` |
| Desktop | `.\gradlew.bat :desktopApp:run` |
| Android (gerar APK de depuração) | `.\gradlew.bat :androidApp:assembleDebug` |

A Web foi executada em [localhost:8081](http://localhost:8081). Faça login ou crie uma conta para acessar a tela inicial. O frontend usa `http://localhost:8080` como endereço da API. Na execução Android, ajuste a URL em `ApiClient.kt` conforme o ambiente: `http://10.0.2.2:8080` no emulador Android padrão ou o IP local do PC ao usar um dispositivo na mesma rede. Para executar o alvo iOS no simulador, use macOS e Xcode.

## Monitoramento IoT

O percurso da leitura é: **sensor → ESP32 → broker MQTT → ponte Python → API Spring Boot → tela Ambiente de secagem**.

### Opção A — Simulação no Wokwi

O fluxo completo foi validado com **ESP32 e DHT22 simulados**. No projeto Wokwi da demonstração, o sinal do DHT22 usa o **GPIO 15**, e o sketch usa as bibliotecas **DHT sensor library for ESPx** e **PubSubClient**. A rede simulada é `Wokwi-GUEST`.

O sketch publica no broker de teste `test.mosquitto.org:1883`, no tópico `limp-ecologic/demo-83c6e24b/ambiente`, usando o mesmo formato consumido pela ponte:

```json
{"temperatura":24.0,"umidade":60.0}
```

O projeto de simulação do Wokwi é mantido à parte. O repositório inclui a ponte Python.

1. Inicie o backend e abra a aplicação na tela **Ambiente de secagem**.
2. Na raiz do repositório, rode os comandos abaixo. Instale a dependência apenas na primeira execução.

   ```powershell
   py -m pip install "paho-mqtt>=2,<3"
   py ponte_wokwi.py
   ```

3. Informe no terminal o e-mail e a senha de uma conta da aplicação. A ponte usa essas credenciais localmente para autenticar o envio à API.
4. Inicie a simulação. Quando a ponte registrar **HTTP 201**, altere a temperatura ou a umidade clicando no DHT22. Confira a atualização na tela. Use `Ctrl+C` para encerrar a ponte.

### Opção B — Montagem física

A versão física prevê **ESP32 com DHT11**. A montagem foi tentada, mas o DHT11 ainda não respondeu ao teste no Monitor Serial. O fluxo completo com o sensor físico segue pendente de validação.

1. Confirme a pinagem do seu módulo antes de alimentar o circuito. Para um módulo de três pinos identificado, ligue `VCC` a `3V3`, `GND` a `GND` e `DATA/S` ao GPIO configurado no sketch.
2. No Arduino IDE, selecione a placa e a porta do ESP32. Teste a leitura do DHT11 no Monitor Serial a **115200 baud**.
3. Após obter leituras válidas, adapte o sketch da simulação para `DHTesp::DHT11`, use a rede Wi-Fi da montagem e mantenha o mesmo broker, tópico e formato JSON da ponte.
4. Pare a simulação do Wokwi durante o teste físico para identificar a origem das leituras. Execute a ponte e confira os valores na tela da aplicação.

O broker usado na demonstração é público e destinado a testes. Publique nele somente as medições de demonstração. Senhas e tokens ficam fora do MQTT.

## API e testes

| Recurso | Rotas principais |
| --- | --- |
| Cadastro e login | `POST /api/auth/signup` e `POST /api/auth/signin` |
| Clientes | `/api/clientes` |
| Agendamentos | `/api/agendamentos` |
| Enviar medição | `POST /api/ambiente/leituras` |
| Consultar última medição | `GET /api/ambiente/ultima-leitura` |

O endpoint de consulta da última medição retorna **204** enquanto não houver uma leitura. A partir da pasta `backend`, execute `.\gradlew.bat test` para rodar os testes disponíveis. O projeto inclui um teste de inicialização do contexto Spring, que usa a configuração do backend.

A versão Web e o fluxo simulado de IoT foram validados. Desktop, Android e iOS constam na estrutura do projeto e têm procedimentos de execução próprios.

## Considerações finais

O Limp Ecologic foi desenvolvido para facilitar a organização dos serviços de higienização de estofados. A aplicação reúne o cadastro de clientes, o gerenciamento de agendamentos e o acompanhamento das condições do ambiente de secagem.

O projeto integrou a interface em Kotlin Multiplatform à API REST em Spring Boot. Os dados de usuários, clientes e agendamentos são armazenados no MySQL, e o acesso às rotas protegidas utiliza autenticação por JWT.

A versão Web e o fluxo de monitoramento simulado foram validados. Na demonstração, as leituras de temperatura e umidade do sensor no Wokwi chegaram à tela **Ambiente de secagem** por meio de MQTT, da ponte Python e da API. A validação com o ESP32 e o DHT11 físicos fica como próxima etapa.
