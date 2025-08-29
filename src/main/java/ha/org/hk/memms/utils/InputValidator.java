package ha.org.hk.memms.utils;

import com.mysql.cj.x.protobuf.MysqlxDatatypes;
import ha.org.hk.memms.annotation.VaildInput;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class InputValidator implements ConstraintValidator <VaildInput, String>{
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // Validation policy
        Pattern regE =  Pattern.compile( "[\\r\\n\\f\\v]");
        Matcher matcher = regE.matcher(value);
        if(matcher.find()){
            return false;
        }
        return true;
    }
}
