package com.lyra.edgegateway.service;

import com.lyra.edgegateway.config.MqttProperties;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
@Slf4j
@ConditionalOnProperty(prefix = "mqtt", name = "enabled", havingValue = "true")
public class MqttClientService {

    private final MqttProperties properties;

    private MqttClient client;

    public MqttClientService(MqttProperties properties) {
        this.properties = properties;
    }

    @PostConstruct
    public void init() throws MqttException {
        connect();
    }

    private void connect() throws MqttException {
        client = new MqttClient(
                properties.getBrokerUrl(),
                properties.getClientId(),
                null
        );

        MqttConnectOptions options = new MqttConnectOptions();
        options.setAutomaticReconnect(true);
        options.setCleanSession(true);
        options.setConnectionTimeout(10);
        options.setKeepAliveInterval(30);

        if (properties.getUsername() != null && !properties.getUsername().isBlank()) {
            options.setUserName(properties.getUsername());
        }

        if (properties.getPassword() != null && !properties.getPassword().isBlank()) {
            options.setPassword(properties.getPassword().toCharArray());
        }

        client.setCallback(new MqttCallbackExtended() {

            @Override
            public void connectComplete(boolean reconnect, String serverURI) {
                System.out.println("MQTT 连接成功，reconnect = " + reconnect + ", serverURI = " + serverURI);

                try {
                    subscribeDefaultTopics();
                } catch (MqttException e) {
                    System.err.println("MQTT 订阅失败：" + e.getMessage());
                    e.printStackTrace();
                }
            }

            @Override
            public void connectionLost(Throwable cause) {
                System.err.println("MQTT 连接断开：" + cause.getMessage());
            }

            @Override
            public void messageArrived(String topic, MqttMessage message) {
                String payload = new String(message.getPayload(), StandardCharsets.UTF_8);

                System.out.println("收到 MQTT 消息");
                System.out.println("topic = " + topic);
                System.out.println("payload = " + payload);

                // 这里写你的业务处理逻辑
                handleMessage(topic, payload);
            }

            @Override
            public void deliveryComplete(IMqttDeliveryToken token) {
                // 发布完成回调，一般可以不处理
            }
        });

        client.connect(options);
    }

    private void subscribeDefaultTopics() throws MqttException {
        List<String> topics = properties.getTopics();
        if (topics == null || topics.isEmpty()) {
            return;
        }

        for (String topic : topics) {
            client.subscribe(topic, properties.getQos());
            System.out.println("订阅 MQTT topic：" + topic);
        }
    }

    private void handleMessage(String topic, String payload) {
        log.info("mqtt接收到消息， topic:{}, payload:{}", topic, payload);
        if (topic.startsWith("device/")) {
            System.out.println("处理设备消息：" + payload);
        }
    }

    public void publish(String topic, String payload) throws MqttException {
        publish(topic, payload, properties.getQos(), false);
    }

    public void publish(String topic, String payload, int qos, boolean retained) throws MqttException {
        if (client == null || !client.isConnected()) {
            throw new IllegalStateException("MQTT 客户端未连接");
        }

        MqttMessage message = new MqttMessage(payload.getBytes(StandardCharsets.UTF_8));
        message.setQos(qos);
        message.setRetained(retained);

        client.publish(topic, message);
    }

    @PreDestroy
    public void destroy() {
        try {
            if (client != null && client.isConnected()) {
                client.disconnect();
                client.close();
            }
        } catch (MqttException e) {
            e.printStackTrace();
        }
    }
}
