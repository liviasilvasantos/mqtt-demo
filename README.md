# MQTT Spring Boot Demo

Este projeto demonstra uma arquitetura básica pub/sub utilizando **Spring Boot**, **MQTT (Eclipse Mosquitto)** e uma interface visual de monitoramento (**MQTTX Web**).

## Arquitetura do Sistema

O sistema é composto por:
1. **MQTT Broker (Eclipse Mosquitto)**: Broker de mensagens configurado para rodar em TCP (`1883`) e WebSockets (`9001`).
2. **Spring Boot App**:
   - **Publishers (Simuladores)**: Dois sensores simulados (`sensor-temp-01` e `sensor-temp-02`) que publicam dados JSON em tópicos específicos (`sensors/sensor-temp-01` e `sensors/sensor-temp-02`) em intervalos de 5 e 8 segundos respectivamente.
   - **Subscriber**: Um componente Spring Integration que se inscreve no wildcard `sensors/+`, recebe as mensagens e as loga no console.
3. **MQTTX Web**: Visualizador web rodando em `http://localhost:8081` para acompanhar as mensagens em tempo real.

---

## Estrutura do Código Criado

*   [`pom.xml`](file:///Users/coruja/Desenvolvimento/estudos/curso-system-design/mqtt/pom.xml): Dependências do Spring Boot, Spring Integration MQTT e Paho Client.
*   [`Dockerfile`](file:///Users/coruja/Desenvolvimento/estudos/curso-system-design/mqtt/Dockerfile): Build multi-stage para gerar e rodar a aplicação Java.
*   [`docker-compose.yml`](file:///Users/coruja/Desenvolvimento/estudos/curso-system-design/mqtt/docker-compose.yml): Configuração para subir todos os containers de forma orquestrada.
*   [`mosquitto/config/mosquitto.conf`](file:///Users/coruja/Desenvolvimento/estudos/curso-system-design/mqtt/mosquitto/config/mosquitto.conf): Configuração do broker habilitando WebSockets.
*   [`MqttConfig.java`](file:///Users/coruja/Desenvolvimento/estudos/curso-system-design/mqtt/src/main/java/com/example/mqttdemo/config/MqttConfig.java): Configuração do cliente MQTT, Gateway de saída e Adapter de entrada.
*   [`SensorData.java`](file:///Users/coruja/Desenvolvimento/estudos/curso-system-design/mqtt/src/main/java/com/example/mqttdemo/model/SensorData.java): Modelo de dados que representa as leituras dos sensores.
*   [`SensorSimulator.java`](file:///Users/coruja/Desenvolvimento/estudos/curso-system-design/mqtt/src/main/java/com/example/mqttdemo/simulator/SensorSimulator.java): Agendador que gera e envia as medições fictícias.
*   [`MqttSubscriber.java`](file:///Users/coruja/Desenvolvimento/estudos/curso-system-design/mqtt/src/main/java/com/example/mqttdemo/subscriber/MqttSubscriber.java): Listener de mensagens do broker.

---

## Como Executar

### Pré-requisitos
*   **Docker** e **Docker Compose** instalados e em execução.

### Passo a Passo

1.  **Inicie o conjunto com o Docker Compose:**
    ```bash
    docker compose up --build
    ```
    *Isso vai compilar a aplicação Java, criar as imagens e iniciar o broker, o visualizador e a aplicação Spring Boot.*

2.  **Verifique os Logs da Aplicação:**
    No console você verá os logs de publicação e recepção:
    ```text
    PUBLISHER simulating sensor: sensor-temp-01 publishing to topic [sensors/sensor-temp-01] payload: {"sensorId":"sensor-temp-01","timestamp":"...","temperature":22.45,"humidity":58.10}
    =========================================
    SUBSCRIBER RECEIVED MQTT MESSAGE
    Topic  : sensors/sensor-temp-01
    Payload: {"sensorId":"sensor-temp-01","timestamp":"...","temperature":22.45,"humidity":58.10}
    =========================================
    ```

3.  **Visualizar mensagens via MQTTX Web:**
    *   Abra no seu navegador: **`http://localhost:8081`**
    *   Clique em **"+ New Connection"** para se conectar ao broker.
    *   Preencha os campos de conexão:
        *   **Name**: `Visualizador`
        *   **Host**: `localhost` (ou o IP da sua máquina se estiver rodando o Docker de forma isolada)
        *   **Port**: `9001`
        *   **SSL/TLS**: Desmarcado (`false`)
        *   **Path**: `/mqtt` (muito importante para conexões WebSocket!)
    *   Clique em **"Connect"** (canto superior direito).
    *   Com a conexão ativa, clique em **"+ New Subscription"** no painel central.
    *   No campo **Topic**, digite: `sensors/#` ou `sensors/+` e clique em **Confirm**.
    *   Pronto! Você começará a ver as mensagens geradas pelos dois sensores simulados em tempo real na tela.
