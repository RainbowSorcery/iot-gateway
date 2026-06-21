package com.lyra.edgegateway.config;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Schema(description = "MQTT connection and subscription configuration.")
@Component
@ConfigurationProperties(prefix = "mqtt")
@Data
public class MqttProperties {

    @Schema(description = "MQTT broker address.", example = "tcp://127.0.0.1:1883")
    private String brokerUrl;

    @Schema(description = "MQTT client identifier.", example = "springboot-mqtt-client")
    private String clientId;

    @Schema(description = "MQTT broker username.", nullable = true)
    private String username;

    @Schema(description = "MQTT broker password.", nullable = true, accessMode = Schema.AccessMode.WRITE_ONLY)
    private String password;

    @Schema(description = "MQTT topic filters to subscribe to.", example = "[\"test/#\", \"device/+/status\"]")
    private List<String> topics;

    @Schema(description = "MQTT quality of service level.", example = "1", allowableValues = {"0", "1", "2"})
    private int qos = 1;


}
