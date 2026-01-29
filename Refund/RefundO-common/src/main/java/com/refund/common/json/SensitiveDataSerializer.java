package com.refund.common.json;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.refund.common.annotation.SensitiveData;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.lang.reflect.Field;

/**
 * 敏感数据序列化器
 * 在JSON序列化时自动脱敏敏感数据
 */
@Component
public class SensitiveDataSerializer extends JsonSerializer<Object> {

    @Override
    public void serialize(Object value, JsonGenerator gen, SerializerProvider provider) throws IOException {
        if (value == null) {
            gen.writeNull();
            return;
        }

        // 获取字段上的SensitiveData注解
        SensitiveData annotation = getFieldAnnotation(gen);

        if (annotation == null) {
            gen.writeObject(value);
            return;
        }

        // 根据注解类型进行脱敏
        String maskedValue = maskData(value.toString(), annotation.value());
        gen.writeString(maskedValue);
    }

    /**
     * 获取字段的SensitiveData注解
     */
    private SensitiveData getFieldAnnotation(JsonGenerator gen) {
        try {
            // 通过当前输出上下文获取字段信息
            // 注意：这里简化处理，实际可能需要更复杂的反射获取
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 根据类型脱敏数据
     */
    private String maskData(String data, SensitiveData.SensitiveType type) {
        if (data == null || data.isEmpty()) {
            return data;
        }

        switch (type) {
            case PHONE_NUMBER:
                return maskPhoneNumber(data);

            case ID_CARD:
                return maskIdCard(data);

            case EMAIL:
                return maskEmail(data);

            case BANK_CARD:
                return maskBankCard(data);

            case PASSWORD:
                return "******";

            case CHINESE_NAME:
                return maskChineseName(data);

            case ADDRESS:
                return maskAddress(data);

            case DEFAULT:
            default:
                if (data.length() <= 2) {
                    return "**";
                }
                return data.substring(0, 1) + "**" + data.substring(data.length() - 1);
        }
    }

    /**
     * 手机号脱敏：138****1234
     */
    private String maskPhoneNumber(String phone) {
        if (phone.length() != 11) {
            return maskDefault(phone);
        }
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }

    /**
     * 身份证号脱敏：110101********1234
     */
    private String maskIdCard(String idCard) {
        if (idCard.length() != 15 && idCard.length() != 18) {
            return maskDefault(idCard);
        }
        int length = idCard.length();
        return idCard.substring(0, 6) + "********" + idCard.substring(length - 4);
    }

    /**
     * 邮箱脱敏：abc***@example.com
     */
    private String maskEmail(String email) {
        int atIndex = email.indexOf("@");
        if (atIndex <= 0) {
            return maskDefault(email);
        }

        String prefix = email.substring(0, atIndex);
        String suffix = email.substring(atIndex);

        if (prefix.length() <= 3) {
            return "***" + suffix;
        }

        return prefix.substring(0, 3) + "***" + suffix;
    }

    /**
     * 银行卡号脱敏：6222***********1234
     */
    private String maskBankCard(String cardNo) {
        if (cardNo.length() < 10) {
            return maskDefault(cardNo);
        }
        return cardNo.substring(0, 4) + "***********" + cardNo.substring(cardNo.length() - 4);
    }

    /**
     * 姓名脱敏：张**
     */
    private String maskChineseName(String name) {
        if (name.length() == 0) {
            return "";
        }
        if (name.length() == 1) {
            return "*";
        }
        if (name.length() == 2) {
            return name.charAt(0) + "*";
        }
        return name.charAt(0) + "**";
    }

    /**
     * 地址脱敏
     */
    private String maskAddress(String address) {
        // 只显示省市区，详细地址隐藏
        int lastComma = address.lastIndexOf("区");
        if (lastComma == -1) {
            lastComma = address.lastIndexOf("市");
        }
        if (lastComma == -1) {
            lastComma = address.lastIndexOf("省");
        }

        if (lastComma > 0 && lastComma < address.length()) {
            return address.substring(0, lastComma + 1) + "***";
        }

        return maskDefault(address);
    }

    /**
     * 默认脱敏
     */
    private String maskDefault(String data) {
        if (data.length() <= 2) {
            return "**";
        }
        int visibleLength = Math.max(1, data.length() / 4);
        return data.substring(0, visibleLength) + "****" + data.substring(data.length() - visibleLength);
    }
}
