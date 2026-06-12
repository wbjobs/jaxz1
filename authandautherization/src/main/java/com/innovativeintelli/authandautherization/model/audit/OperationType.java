package com.innovativeintelli.authandautherization.model.audit;

public enum OperationType {
    LOGIN("用户登录"),
    REGISTER("用户注册"),
    TOKEN_VALIDATE("令牌验证"),
    INFO_MODIFY("信息修改");

    private final String description;

    OperationType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
