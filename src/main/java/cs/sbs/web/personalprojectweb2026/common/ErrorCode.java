package cs.sbs.web.personalprojectweb2026.common;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    SUCCESS(0, "success"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或令牌无效"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    CONFLICT(409, "资源冲突"),
    VALIDATION_FAILED(422, "参数校验失败"),
    FILE_UPLOAD_FAILED(4001, "文件上传失败"),
    AI_SERVICE_ERROR(503, "AI 服务暂时不可用"),
    INTERNAL_ERROR(500, "系统内部错误");

    private final int code;
    private final String message;
}
