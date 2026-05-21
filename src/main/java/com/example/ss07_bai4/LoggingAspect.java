package com.example.ss07_bai4;

import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger logger =
            LoggerFactory.getLogger(LoggingAspect.class);

    @AfterThrowing(
            pointcut = "execution(* com.example.ss07_bai4.CourseService.*.*(..))",
            throwing = "ex"
    )
    public void logException(Exception ex) {

        logger.error(
                "Lỗi xảy ra trong Service: {}",
                ex.getMessage(),
                ex
        );
    }
}