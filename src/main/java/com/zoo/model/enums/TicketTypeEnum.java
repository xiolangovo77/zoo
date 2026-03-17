package com.zoo.model.enums;

import java.util.Arrays;

public enum TicketTypeEnum {
    ADULT(1, "成人票"),
    CHILD(2, "儿童票"),
    DISCOUNT(3, "优待票");

    private final int code;
    private final String desc;

    TicketTypeEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public int getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public static boolean isValid(Integer code) {
        if (code == null) return false;
        return Arrays.stream(values()).anyMatch(e -> e.code == code);
    }
}

