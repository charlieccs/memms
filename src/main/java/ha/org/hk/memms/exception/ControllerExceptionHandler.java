package ha.org.hk.memms.exception;

import ha.org.hk.memms.pojo.vo.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class ControllerExceptionHandler {

    @ExceptionHandler(Exception.class)
    public Result<String> handleException(Exception e) {
        log.error("Exception", e);
        if(e instanceof GenericException){
            return Result.error(e.getMessage());
        }
        else{
            return Result.error("system error. Please contact the administrator");
        }
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<String> handleValidationExceptions(MethodArgumentNotValidException e) {
        log.error("Exception", e);
        List<String> errors = new ArrayList<String>();
        e.getBindingResult().getAllErrors().forEach((error) -> {
            errors.add(((FieldError) error).getField());
        });
        return Result.error("Input field(s) with invalid format: " + errors.toString());
    }

//    @ExceptionHandler(RuntimeException.class)
//    public Result<String> handRuntimeException(RuntimeException e) {
//        log.error("RuntimeException", e);
//        return Result.error(StringUtils.hasLength(e.getMessage()) ? e.getMessage() : "system error. Please contact the administrator");
//    }
}
