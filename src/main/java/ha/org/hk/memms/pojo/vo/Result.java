package ha.org.hk.memms.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class Result<T> implements Serializable {
    private static final long serialVersionUID = 1L;
    private Integer code;
    private String message;
    private T data;

    public static <E> Result<E> success(E data) {
        return new Result<>(1, "success", data);
    }

    public static Result success() {
        return new Result<>(1, "success", null);
    }

    public static <E> Result<E> error(String message) {
        return new Result<>(0, message, null);
    }

    public static <E> Result<E> error(Integer code, String message) {
        return new Result<>(code, message, null);
    }
}
