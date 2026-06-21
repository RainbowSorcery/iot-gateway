package com.lyra.edgegateway.adapter.protocol;

import com.lyra.edgegateway.entity.DeviceInfo;
import com.lyra.edgegateway.entity.adapter.DeviceCommand;
import com.lyra.edgegateway.entity.adapter.DeviceMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * BX-5(M)K/BX-6K(YY) 字库控制器协议适配器。
 *
 * <p>SHOW 参数：text/content、width、height 为必填项；x、y、areaId、runMode、timeout、
 * alignment、singleLine、newLine、effect、speed、stayTime、fontName、color 等为可选项。</p>
 */
@Component
@Slf4j
public class YiguanLEDAdapter implements DeviceProtocolAdapter {

    private static final Set<String> SUPPORTED_COMMANDS = Set.of("SHOW");
    private static final byte[] FRAME_HEAD = {
            (byte) 0xA5, (byte) 0xA5, (byte) 0xA5, (byte) 0xA5,
            (byte) 0xA5, (byte) 0xA5, (byte) 0xA5, (byte) 0xA5
    };
    private static final int FRAME_TAIL = 0x5A;
    private static final int BASE_HEADER_LENGTH = 14;
    private static final int BAR_CODE_LENGTH = 16;
    private static final int MAX_DYNAMIC_AREA_DATA_LENGTH = 1024;

    @Override
    public String protocolType() {
        return "yiguanLedDisplay";
    }

    @Override
    public boolean supportCommand(String commandType) {
        return commandType != null && SUPPORTED_COMMANDS.contains(commandType.trim().toUpperCase(Locale.ROOT));
    }

    @Override
    public byte[] encodeCommand(DeviceInfo deviceInfo, DeviceCommand deviceCommand) {
        if (deviceCommand == null || !supportCommand(deviceCommand.getCommandType())) {
            log.warn("拒绝编码不支持的LED 命令: deviceId={}, commandType={}",
                    deviceId(deviceInfo), deviceCommand == null ? null : deviceCommand.getCommandType());
            throw new IllegalArgumentException("不支持的LED 命令");
        }
        log.debug("开始编码LED 命令: deviceId={}, commandId={}, commandType={}",
                deviceId(deviceInfo), deviceCommand.getCommandId(), deviceCommand.getCommandType());
        byte[] frame = encodeShow(deviceInfo, deviceCommand.getParms());
        log.info("LED 命令编码完成: deviceId={}, commandId={}, commandType={}, frameLength={}, frameHex={}",
                deviceId(deviceInfo), deviceCommand.getCommandId(), deviceCommand.getCommandType(),
                frame.length, hexSummary(frame));
        return frame;
    }

    private byte[] encodeShow(DeviceInfo deviceInfo, Map<String, Object> parameters) {
        Map<String, Object> params = parameters == null ? Map.of() : parameters;
        byte[] areaData = encodeAreaData(params);
        if (areaData.length > MAX_DYNAMIC_AREA_DATA_LENGTH) {
            log.warn("LED 动态区数据超限: deviceId={}, areaDataLength={}, maxLength={}",
                    deviceId(deviceInfo), areaData.length, MAX_DYNAMIC_AREA_DATA_LENGTH);
            throw new IllegalArgumentException("动态区数据不能超过 1024 字节");
        }

        log.debug("构建LED 动态区: deviceId={}, areaId={}, x={}, y={}, width={}, height={}, "
                        + "effect={}, areaDataLength={}",
                deviceId(deviceInfo), intParam(params, "areaId", 0, 0, 4),
                intParam(params, "x", 0, 0, 0x7FFF), intParam(params, "y", 0, 0, 0xFFFF),
                requiredInt(params, "width", 1, 0x7FFF), requiredInt(params, "height", 1, 0xFFFF),
                intParam(params, "effect", 0x01, 1, 6), areaData.length);

        ByteArrayOutputStream data = new ByteArrayOutputStream();
        data.write(0xA3);
        data.write(0x06);
        data.write(booleanParam(params, "response", true) ? 0x01 : 0x02);
        data.write(byteParam(params, "processMode", 0x01, 0, 1));
        data.write(0x00);
        writeDeleteAreas(data, params);
        data.write(0x01);
        writeLittleEndian(data, areaData.length, 2);
        data.writeBytes(areaData);

        return encodeFrame(deviceInfo, params, data.toByteArray());
    }

    private byte[] encodeAreaData(Map<String, Object> params) {
        String text = requiredText(params);
        Charset charset = resolveCharset(stringParam(params, "charset", "GB2312"));
        String content = booleanParam(params, "rawContent", false) || text.startsWith("\\F")
                ? text
                : stylePrefix(params, text) + text;
        if (!charset.newEncoder().canEncode(content)) {
            throw new IllegalArgumentException("显示内容包含 " + charset.name() + " 无法编码的字符");
        }
        byte[] contentBytes = content.getBytes(charset);

        int width = requiredInt(params, "width", 1, 0x7FFF);
        int height = requiredInt(params, "height", 1, 0xFFFF);
        int x = intParam(params, "x", 0, 0, 0x7FFF);
        int y = intParam(params, "y", 0, 0, 0xFFFF);

        ByteArrayOutputStream area = new ByteArrayOutputStream();
        area.write(byteParam(params, "areaType", 0x00, 0, 0xFF));
        writeLittleEndian(area, encodeHorizontalCoordinate(x), 2);
        writeLittleEndian(area, y, 2);
        writeLittleEndian(area, encodeHorizontalCoordinate(width), 2);
        writeLittleEndian(area, height, 2);
        area.write(byteParam(params, "areaId", 0, 0, 4));
        area.write(byteParam(params, "lineSpacing", 0, 0, 0xFF));
        area.write(byteParam(params, "runMode", 0, 0, 5));
        writeLittleEndian(area, intParam(params, "timeout", 0, 0, 0xFFFF), 2);
        area.write(0x00); // SoundMode，普通 BX-5K/BX-6K 文本显示不启用语音。
        area.write(0x00); // ExtendParaLen。
        area.write(byteParam(params, "alignment", 0, 0, 0x0A));
        area.write(byteParam(params, "singleLine", 0x02, 1, 2));
        area.write(byteParam(params, "newLine", 0x02, 1, 2));
        area.write(byteParam(params, "effect", 0x01, 1, 6));
        area.write(byteParam(params, "exitMode", 0, 0, 0xFF));
        area.write(byteParam(params, "speed", 4, 0, 0x18));
        area.write(byteParam(params, "stayTime", 2, 0, 0xFF));
        writeLittleEndian(area, contentBytes.length, 4);
        area.writeBytes(contentBytes);
        return area.toByteArray();
    }

    private byte[] encodeFrame(DeviceInfo deviceInfo, Map<String, Object> params, byte[] data) {
        if (data.length > 0xFFFF) {
            throw new IllegalArgumentException("协议数据域不能超过 65535 字节");
        }

        ByteArrayOutputStream packet = new ByteArrayOutputStream();
        writeLittleEndian(packet, intParam(params, "screenAddress", 0x0001, 0, 0xFFFF), 2);
        writeLittleEndian(packet, intParam(params, "sourceAddress", 0x8000, 0, 0xFFFF), 2);
        writeLittleEndian(packet, 0, 3);
        packet.write(0x00); // Option，不发送 BarCode。
        packet.write(0x00); // CheckMode，CRC16。
        packet.write(byteParam(params, "displayMode", 0x00, 0, 1));
        packet.write(resolveDeviceType(deviceInfo, params));
        packet.write(byteParam(params, "protocolVersion", 0x02, 0, 0xFF));
        writeLittleEndian(packet, data.length, 2);
        packet.writeBytes(data);

        byte[] checkedData = packet.toByteArray();
        int checksum = crc16(checkedData);
        writeLittleEndian(packet, checksum, 2);

        ByteArrayOutputStream frame = new ByteArrayOutputStream();
        frame.writeBytes(FRAME_HEAD);
        frame.writeBytes(escape(packet.toByteArray()));
        frame.write(FRAME_TAIL);
        byte[] frameBytes = frame.toByteArray();
        log.debug("LED 帧构建完成: deviceId={}, deviceType={}, dataLength={}, packetLength={}, "
                        + "frameLength={}, crc={}",
                deviceId(deviceInfo), hex(resolveDeviceType(deviceInfo, params)), data.length,
                packet.size(), frameBytes.length, String.format("0x%04X", checksum));
        return frameBytes;
    }

    @Override
    public DeviceMessage decodeCommand(DeviceInfo deviceInfo, byte[] payload) {
        log.debug("开始解析LED 响应: deviceId={}, frameLength={}, frameHex={}",
                deviceId(deviceInfo), payload == null ? 0 : payload.length, hexSummary(payload));
        byte[] packet = decodeFrame(payload);
        int option = unsigned(packet[7]);
        int headerLength = BASE_HEADER_LENGTH + ((option & 0x01) == 1 ? BAR_CODE_LENGTH : 0);
        int dataLengthOffset = headerLength - 2;
        int dataLength = readLittleEndian(packet, dataLengthOffset, 2);
        int expectedLength = headerLength + dataLength + 2;
        if (packet.length != expectedLength) {
            log.warn("LED 响应长度错误: deviceId={}, actualLength={}, expectedLength={}, dataLength={}",
                    deviceId(deviceInfo), packet.length, expectedLength, dataLength);
            throw new IllegalArgumentException("LED 响应报文长度错误");
        }

        int expectedCrc = readLittleEndian(packet, packet.length - 2, 2);
        int actualCrc = crc16(Arrays.copyOf(packet, packet.length - 2));
        if (expectedCrc != actualCrc) {
            log.warn("LED 响应 CRC 校验失败: deviceId={}, expectedCrc={}, actualCrc={}, frameHex={}",
                    deviceId(deviceInfo), String.format("0x%04X", expectedCrc),
                    String.format("0x%04X", actualCrc), hexSummary(payload));
            throw new IllegalArgumentException("LED 响应报文 CRC 校验失败");
        }
        if (dataLength < 5) {
            log.warn("LED 响应数据域不完整: deviceId={}, dataLength={}", deviceId(deviceInfo), dataLength);
            throw new IllegalArgumentException("LED 响应数据域不完整");
        }

        int dataOffset = headerLength;
        int commandGroup = unsigned(packet[dataOffset]);
        int command = unsigned(packet[dataOffset + 1]);
        int commandError = unsigned(packet[dataOffset + 2]);
        boolean ack = commandGroup == 0xA0 && command == 0x00 && commandError == 0;

        Map<String, Object> resultPayload = new LinkedHashMap<>();
        resultPayload.put("commandGroup", hex(commandGroup));
        resultPayload.put("command", hex(command));
        resultPayload.put("errorCode", commandError);
        resultPayload.put("error", errorName(commandError));
        if (dataLength > 5) {
            resultPayload.put("data", Arrays.copyOfRange(packet, dataOffset + 5, dataOffset + dataLength));
        }

        DeviceMessage message = new DeviceMessage();
        message.setDeviceCode(deviceInfo == null ? null : deviceInfo.getDeviceId());
        message.setMessageType(ack ? "ACK" : commandGroup == 0xA0 && command == 0x01 ? "NACK" : "RESPONSE");
        message.setResult(commandError == 0 && !(commandGroup == 0xA0 && command == 0x01));
        message.setPayload(resultPayload);
        message.setRawHex(payload.clone());
        if (message.isResult()) {
            log.info("LED 响应成功: deviceId={}, messageType={}, commandGroup={}, command={}, dataLength={}",
                    deviceId(deviceInfo), message.getMessageType(), hex(commandGroup), hex(command), dataLength);
        } else {
            log.warn("LED 响应失败: deviceId={}, messageType={}, commandGroup={}, command={}, "
                            + "errorCode={}, error={}",
                    deviceId(deviceInfo), message.getMessageType(), hex(commandGroup), hex(command),
                    commandError, errorName(commandError));
        }
        return message;
    }

    private byte[] decodeFrame(byte[] payload) {
        if (payload == null || payload.length < FRAME_HEAD.length + BASE_HEADER_LENGTH + 2 + 1) {
            log.warn("LED 响应报文过短: frameLength={}, frameHex={}",
                    payload == null ? 0 : payload.length, hexSummary(payload));
            throw new IllegalArgumentException("LED 响应报文过短");
        }
        int offset = 0;
        while (offset < payload.length && unsigned(payload[offset]) == 0xA5) {
            offset++;
        }
        if (offset == 0 || unsigned(payload[payload.length - 1]) != FRAME_TAIL) {
            log.warn("LED 响应帧头或帧尾错误: headLength={}, tail={}, frameHex={}",
                    offset, hex(unsigned(payload[payload.length - 1])), hexSummary(payload));
            throw new IllegalArgumentException("LED 响应帧头或帧尾错误");
        }
        return unescape(Arrays.copyOfRange(payload, offset, payload.length - 1));
    }

    private byte[] escape(byte[] data) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        for (byte value : data) {
            switch (unsigned(value)) {
                case 0xA5 -> {
                    output.write(0xA6);
                    output.write(0x02);
                }
                case 0xA6 -> {
                    output.write(0xA6);
                    output.write(0x01);
                }
                case 0x5A -> {
                    output.write(0x5B);
                    output.write(0x02);
                }
                case 0x5B -> {
                    output.write(0x5B);
                    output.write(0x01);
                }
                default -> output.write(value);
            }
        }
        return output.toByteArray();
    }

    private byte[] unescape(byte[] data) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        for (int i = 0; i < data.length; i++) {
            int value = unsigned(data[i]);
            if ((value == 0xA6 || value == 0x5B) && i + 1 < data.length) {
                int next = unsigned(data[i + 1]);
                if (value == 0xA6 && next == 0x02) {
                    output.write(0xA5);
                    i++;
                    continue;
                }
                if (value == 0xA6 && next == 0x01) {
                    output.write(0xA6);
                    i++;
                    continue;
                }
                if (value == 0x5B && next == 0x02) {
                    output.write(0x5A);
                    i++;
                    continue;
                }
                if (value == 0x5B && next == 0x01) {
                    output.write(0x5B);
                    i++;
                    continue;
                }
            }
            output.write(value);
        }
        return output.toByteArray();
    }

    private void writeDeleteAreas(ByteArrayOutputStream output, Map<String, Object> params) {
        if (booleanParam(params, "deleteAll", false)) {
            output.write(0xFF);
            return;
        }
        List<Integer> areaIds = integerList(params.get("deleteAreaIds"));
        if (areaIds.size() > 5) {
            throw new IllegalArgumentException("最多只能删除 5 个动态区");
        }
        output.write(areaIds.size());
        areaIds.forEach(areaId -> {
            if (areaId < 0 || areaId > 4) {
                throw new IllegalArgumentException("动态区编号必须在 0 到 4 之间");
            }
            output.write(areaId);
        });
    }

    private List<Integer> integerList(Object value) {
        if (value == null) {
            return List.of();
        }
        List<Integer> result = new ArrayList<>();
        if (value instanceof Iterable<?> iterable) {
            iterable.forEach(item -> result.add(parseInt(item, "deleteAreaIds")));
            return result;
        }
        result.add(parseInt(value, "deleteAreaIds"));
        return result;
    }

    private String stylePrefix(Map<String, Object> params, String text) {
        String defaultFont = StandardCharsets.US_ASCII.newEncoder().canEncode(text) ? "E000" : "O000";
        String fontName = stringParam(params, "fontName", defaultFont).toUpperCase(Locale.ROOT);
        if (!fontName.matches("[OE][012][0-4][0-2]")) {
            throw new IllegalArgumentException("fontName 格式错误，例如中文 16 点阵宋体为 O000");
        }
        int color = intParam(params, "color", 1, 1, 7);
        return "\\F" + fontName + "\\C" + color;
    }

    private String requiredText(Map<String, Object> params) {
        Object value = params.containsKey("text") ? params.get("text") : params.get("content");
        if (value == null || value.toString().isBlank()) {
            throw new IllegalArgumentException("SHOW 命令缺少 text/content 参数");
        }
        return value.toString();
    }

    private Charset resolveCharset(String name) {
        if (!Set.of("GB2312", "GBK").contains(name.toUpperCase(Locale.ROOT))) {
            throw new IllegalArgumentException("charset 仅支持 GB2312 或 GBK");
        }
        return Charset.forName(name);
    }

    private int resolveDeviceType(DeviceInfo deviceInfo, Map<String, Object> params) {
        if (params.containsKey("deviceType")) {
            return byteParam(params, "deviceType", 0xFE, 0, 0xFF);
        }
        String model = deviceInfo == null || deviceInfo.getModel() == null
                ? ""
                : deviceInfo.getModel().replace("-", "").toUpperCase(Locale.ROOT);
        if (model.contains("6K1YY")) return 0x64;
        if (model.contains("6K2YY")) return 0x65;
        if (model.contains("6K3YY")) return 0x66;
        if (model.contains("6K1")) return 0x61;
        if (model.contains("6K2")) return 0x62;
        if (model.contains("6K3")) return 0x63;
        if (model.contains("5MK2")) return 0x53;
        if (model.contains("5MK1")) return 0x54;
        if (model.contains("5K2")) return 0x58;
        if (model.contains("5K1")) return 0x51;
        return 0xFE;
    }

    private int encodeHorizontalCoordinate(int pixels) {
        return pixels % 8 == 0 ? pixels / 8 : pixels | 0x8000;
    }

    private int crc16(byte[] data) {
        int crc = 0;
        for (byte value : data) {
            crc ^= unsigned(value);
            for (int i = 0; i < 8; i++) {
                crc = (crc & 1) == 1 ? (crc >>> 1) ^ 0xA001 : crc >>> 1;
            }
        }
        return crc & 0xFFFF;
    }

    private void writeLittleEndian(ByteArrayOutputStream output, long value, int length) {
        for (int i = 0; i < length; i++) {
            output.write((int) (value >>> (8 * i)) & 0xFF);
        }
    }

    private int readLittleEndian(byte[] data, int offset, int length) {
        if (offset < 0 || offset + length > data.length) {
            throw new IllegalArgumentException("LED 响应字段越界");
        }
        int value = 0;
        for (int i = 0; i < length; i++) {
            value |= unsigned(data[offset + i]) << (8 * i);
        }
        return value;
    }

    private int requiredInt(Map<String, Object> params, String name, int min, int max) {
        if (!params.containsKey(name)) {
            throw new IllegalArgumentException("SHOW 命令缺少 " + name + " 参数");
        }
        return checkedInt(parseInt(params.get(name), name), name, min, max);
    }

    private int intParam(Map<String, Object> params, String name, int defaultValue, int min, int max) {
        return params.containsKey(name)
                ? checkedInt(parseInt(params.get(name), name), name, min, max)
                : defaultValue;
    }

    private int byteParam(Map<String, Object> params, String name, int defaultValue, int min, int max) {
        return intParam(params, name, defaultValue, min, max);
    }

    private int parseInt(Object value, String name) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        try {
            return Integer.decode(value.toString().trim());
        } catch (RuntimeException exception) {
            throw new IllegalArgumentException(name + " 必须是整数", exception);
        }
    }

    private int checkedInt(int value, String name, int min, int max) {
        if (value < min || value > max) {
            throw new IllegalArgumentException(name + " 必须在 " + min + " 到 " + max + " 之间");
        }
        return value;
    }

    private boolean booleanParam(Map<String, Object> params, String name, boolean defaultValue) {
        Object value = params.get(name);
        if (value == null) {
            return defaultValue;
        }
        if (value instanceof Number number) {
            return number.intValue() != 0;
        }
        return value instanceof Boolean bool ? bool : Boolean.parseBoolean(value.toString());
    }

    private String stringParam(Map<String, Object> params, String name, String defaultValue) {
        Object value = params.get(name);
        return value == null ? defaultValue : value.toString();
    }

    private int unsigned(byte value) {
        return value & 0xFF;
    }

    private String hex(int value) {
        return String.format("0x%02X", value);
    }

    private String deviceId(DeviceInfo deviceInfo) {
        return deviceInfo == null ? null : deviceInfo.getDeviceId();
    }

    private String hexSummary(byte[] data) {
        if (data == null) {
            return "null";
        }
        int limit = Math.min(data.length, 64);
        StringBuilder result = new StringBuilder(limit * 3);
        for (int i = 0; i < limit; i++) {
            if (i > 0) {
                result.append(' ');
            }
            result.append(String.format("%02X", unsigned(data[i])));
        }
        if (data.length > limit) {
            result.append(" ...(").append(data.length).append(" bytes)");
        }
        return result.toString();
    }

    private String errorName(int code) {
        return switch (code) {
            case 0 -> "ERR_NO";
            case 1 -> "ERR_OUTOFGROUP";
            case 2 -> "ERR_NOCMD";
            case 3 -> "ERR_BUSY";
            case 4 -> "ERR_MEMORYVOLUME";
            case 5 -> "ERR_CHECKSUM";
            case 6 -> "ERR_FILENOTEXIST";
            case 7 -> "ERR_FLASH";
            case 8 -> "ERR_FILE_DOWNLOAD";
            case 9 -> "ERR_FILE_NAME";
            case 10 -> "ERR_FILE_TYPE";
            case 11 -> "ERR_FILE_CRC16";
            case 12 -> "ERR_FONT_NOT_EXIST";
            case 13 -> "ERR_FIRMWARE_TYPE";
            case 14 -> "ERR_DATE_TIME_FORMAT";
            case 15 -> "ERR_FILE_EXIST";
            case 16 -> "ERR_FILE_BLOCK_NUM";
            default -> "ERR_UNKNOWN";
        };
    }
}
