package com.gdlr.model.ENUMS;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum OrderDirEnum implements DictEnum<String>{
    ASC("asc","升序"),
    DESC("desc","降序");
    private final String code;
    private final String desc;
}
