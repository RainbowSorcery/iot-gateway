package com.lyra.edgegateway.adapter.protocol;

import com.lyra.edgegateway.entity.DeviceInfo;
import com.lyra.edgegateway.entity.adapter.DeviceCommand;
import com.lyra.edgegateway.entity.adapter.DeviceMessage;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class YiguanLEDAdapterTests {

    private final YiguanLEDAdapter adapter = new YiguanLEDAdapter();

    @Test
    void shouldEncodeRealtimeDisplayFrameWithCrcAndEscaping() {
        DeviceInfo device = new DeviceInfo();
        device.setModel("BX-6K2-YY");
        DeviceCommand command = showCommand(Map.of(
                "text", "AZ[",
                "rawContent", true,
                "width", 192,
                "height", 32,
                "screenAddress", 0x00A5,
                "effect", 3
        ));

        byte[] frame = adapter.encodeCommand(device, command);

        assertArrayEquals(new byte[]{
                (byte) 0xA5, (byte) 0xA5, (byte) 0xA5, (byte) 0xA5,
                (byte) 0xA5, (byte) 0xA5, (byte) 0xA5, (byte) 0xA5
        }, java.util.Arrays.copyOf(frame, 8));
        assertEquals(0x5A, frame[frame.length - 1] & 0xFF);
        assertTrue(contains(frame, new byte[]{(byte) 0xA6, 0x02}));
        assertTrue(contains(frame, new byte[]{0x5B, 0x01}));
    }

    @Test
    void shouldDecodeAckResponse() {
        DeviceInfo device = new DeviceInfo();
        device.setDeviceId("LED-01");
        byte[] response = responseFrame(0x00, 0x00);

        DeviceMessage message = adapter.decodeCommand(device, response);

        assertTrue(message.isResult());
        assertEquals("ACK", message.getMessageType());
        assertEquals("LED-01", message.getDeviceCode());
        assertEquals("ERR_NO", message.getPayload().get("error"));
    }

    @Test
    void shouldDecodeNackError() {
        DeviceMessage message = adapter.decodeCommand(null, responseFrame(0x01, 0x05));

        assertEquals(false, message.isResult());
        assertEquals("NACK", message.getMessageType());
        assertEquals("ERR_CHECKSUM", message.getPayload().get("error"));
    }

    @Test
    void shouldRequireDisplaySize() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> adapter.encodeCommand(null, showCommand(Map.of("text", "test")))
        );

        assertEquals("SHOW 命令缺少 width 参数", exception.getMessage());
    }

    private DeviceCommand showCommand(Map<String, Object> params) {
        DeviceCommand command = new DeviceCommand();
        command.setCommandType("SHOW");
        command.setParms(params);
        return command;
    }

    private byte[] responseFrame(int command, int error) {
        ByteArrayOutputStream packet = new ByteArrayOutputStream();
        writeLittleEndian(packet, 0x8000, 2);
        writeLittleEndian(packet, 0x0001, 2);
        writeLittleEndian(packet, 0, 3);
        packet.write(0);
        packet.write(0);
        packet.write(0);
        packet.write(0x65);
        packet.write(0x02);
        writeLittleEndian(packet, 5, 2);
        packet.write(0xA0);
        packet.write(command);
        packet.write(error);
        packet.write(0);
        packet.write(0);
        byte[] checked = packet.toByteArray();
        writeLittleEndian(packet, crc16(checked), 2);

        ByteArrayOutputStream frame = new ByteArrayOutputStream();
        for (int i = 0; i < 8; i++) frame.write(0xA5);
        for (byte value : packet.toByteArray()) {
            int unsigned = value & 0xFF;
            if (unsigned == 0xA5) {
                frame.write(0xA6);
                frame.write(0x02);
            } else if (unsigned == 0xA6) {
                frame.write(0xA6);
                frame.write(0x01);
            } else if (unsigned == 0x5A) {
                frame.write(0x5B);
                frame.write(0x02);
            } else if (unsigned == 0x5B) {
                frame.write(0x5B);
                frame.write(0x01);
            } else {
                frame.write(unsigned);
            }
        }
        frame.write(0x5A);
        return frame.toByteArray();
    }

    private int crc16(byte[] data) {
        int crc = 0;
        for (byte value : data) {
            crc ^= value & 0xFF;
            for (int i = 0; i < 8; i++) {
                crc = (crc & 1) == 1 ? (crc >>> 1) ^ 0xA001 : crc >>> 1;
            }
        }
        return crc & 0xFFFF;
    }

    private void writeLittleEndian(ByteArrayOutputStream output, int value, int length) {
        for (int i = 0; i < length; i++) output.write((value >>> (8 * i)) & 0xFF);
    }

    private boolean contains(byte[] source, byte[] target) {
        outer:
        for (int i = 0; i <= source.length - target.length; i++) {
            for (int j = 0; j < target.length; j++) {
                if (source[i + j] != target[j]) continue outer;
            }
            return true;
        }
        return false;
    }
}
