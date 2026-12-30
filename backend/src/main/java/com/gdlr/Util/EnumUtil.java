package com.gdlr.Util;

import com.gdlr.model.ENUMS.DictEnum;

import java.util.Arrays;
import java.util.Optional;

public class EnumUtil {
    public static <T, E extends Enum<E> & DictEnum<T>> Optional<E> fromCode(
            Class<E> enumClass,T code
    ){

        return Arrays.stream(enumClass.getEnumConstants())
                .filter(e -> java.util.Objects.equals(e.getCode(),code))
                .findFirst();
    }
}
