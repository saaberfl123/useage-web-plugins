package com.saber.handler;

import com.saber.domain.Message;
import com.saber.exception.UnUsefulTokenException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 异常处理器
 */
@Slf4j
@RestControllerAdvice
public class MyExceptionHandler
{
    @ExceptionHandler(value = UnUsefulTokenException.class)
    public ResponseEntity<Message> tokenHandler(UnUsefulTokenException e)
    {
        return ResponseEntity.status(401).body(new Message(401,"token失效",null));
    }



    @ExceptionHandler(value = Exception.class)
    public ResponseEntity<Message> exceptionHandler(Exception e)
    {
        log.error("出现异常",e);
        return ResponseEntity.status(500).body(new Message(500,"服务器内部错误",null));
    }
}