package com.saber.handler;

import com.saber.domain.Message;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 参数校验异常处理
 *
 * <p>把校验失败转成统一的 {@code {code,message,data}} 结构，HTTP 400。</p>
 *
 * <p>覆盖两种场景：</p>
 * <ul>
 *   <li>{@link BindException}：请求体 {@code @RequestBody @Valid} 和
 *       查询对象 {@code @Valid QueryDTO} 校验失败
 *       （{@code MethodArgumentNotValidException} 是它的子类）</li>
 *   <li>{@link ConstraintViolationException}：方法参数上的 {@code @Min} 等，
 *       需要 Controller 类加 {@code @Validated}</li>
 * </ul>
 *
 * @author saber
 */
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice
public class ValidationExceptionHandler {

    /** 请求体 / 查询对象校验失败 */
    @ExceptionHandler(BindException.class)
    public ResponseEntity<Message> handleBindException(BindException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(this::format)
                .findFirst()
                .orElse("参数校验失败");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new Message(400, message, null));
    }

    /** 方法参数校验失败 */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Message> handleConstraintViolation(ConstraintViolationException e) {
        String message = e.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .findFirst()
                .orElse("参数校验失败");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new Message(400, message, null));
    }
    /** json格式错误 **/
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Message> handleNotReadable(HttpMessageNotReadableException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new Message(400, "请求体格式错误", null));
    }

    private String format(FieldError error) {
        return error.getField() + " " + error.getDefaultMessage();
    }
}
