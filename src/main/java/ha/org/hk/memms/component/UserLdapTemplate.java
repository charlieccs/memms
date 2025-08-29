package ha.org.hk.memms.component;

import ha.org.hk.memms.exception.GenericException;
import ha.org.hk.memms.pojo.dto.LdapPerson;
import ha.org.hk.memms.utils.CommonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.ldap.core.AttributesMapper;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.core.support.LdapContextSource;
import org.springframework.ldap.filter.*;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.annotation.PostConstruct;
import javax.naming.NamingException;
import javax.naming.directory.Attributes;
import java.text.MessageFormat;
import java.util.List;
import java.util.Objects;

import static org.springframework.ldap.query.LdapQueryBuilder.query;

@Component
@Slf4j
public class UserLdapTemplate implements HealthIndicator {

    private LdapTemplate ldapTemplate;


    private final static String SAM_ACCOUNT_NAME = "sAMAccountName";
    private final static String PERSON = "person";
    private final static String DISPLAY_NAME = "displayName";
    private final static String LDAP_MAIL = "mail";
    private final static String LDAP_TELEPHONE_NUMBER = "telephoneNumber";
    private final static String LDAP_TITLE = "title";
    private final static String LDAP_DEPARTMENT = "department";
    private final static String LDAP_DELIVERY_OFFICE_NAME = "physicalDeliveryOfficeName";
    private final static String GIVEN_NAME = "givenName";
    
    private final static String OBJECT_CLASS = "objectclass";

    @Value("$memms.userLdap.prefix:null")
    private String prefix;
    @Value("${memms.userLdap.url:null}")
    private String url;

    @Value("${memms.userLdap.base:null}")
    private String base;

    @Value("${memms.userLdap.user:null}")
    private String user;

    @Value("${memms.userLdap.pwd:null}")
    private String pwd;

    @Value("${memms.userLdap.pooled:false}")
    private boolean pooled;

    @Value("${memms.userLdap.ignoreCorpIds:}")
    private String ignoreCorpIds;

    @Value("${memms.userLdap.emailMash:}")
    private String emailMash;

    @Value("${memms.userLdap.displayNameLength:0}")
    private int displayNameLength;

    @Value("${memms.userLdap.titleLength:0}")
    private int titleLength;

    @Value("${memms.userLdap.departmentLength:0}")
    private int departmentLength;

    private final static Filter IS_PERSON_FILTER = new EqualsFilter(OBJECT_CLASS, PERSON);
    protected final PersonAttributesMapper MAPPER_INSTANTS = new PersonAttributesMapper();

    @PostConstruct
    private void init() {
        try {
            LdapContextSource ldapContextSource = new LdapContextSource();
            ldapContextSource.setUrl(url);
            ldapContextSource.setBase(base);
            ldapContextSource.setUserDn(user);
            ldapContextSource.setPassword(pwd);
            ldapContextSource.setPooled(pooled);
            ldapContextSource.afterPropertiesSet();
            ldapTemplate = new LdapTemplate(ldapContextSource);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public List<LdapPerson> auth(String corpId, String corpPwd) throws Exception {
        Objects.requireNonNull(corpId);
        Objects.requireNonNull(corpPwd);
        String sAMAccountName = corpId;

        boolean authenticated = ldapTemplate.authenticate("", "(" + SAM_ACCOUNT_NAME + "=" + sAMAccountName + ")", corpPwd);
        if (authenticated) {
            return ldapTemplate.search(query().where(OBJECT_CLASS).is(PERSON).and(SAM_ACCOUNT_NAME).is(sAMAccountName), MAPPER_INSTANTS);
        } else {
            throw new GenericException("LDAP authentication failed, please check your corpId and password");
        }
    }


    public List<LdapPerson> findByCorpId(String corpId) throws GenericException {
        if (!StringUtils.hasText(corpId)) {
            throw new GenericException("CORP ID must not empty");
        }
        List<LdapPerson> ldapPersonList = ldapTemplate.search(query().where(OBJECT_CLASS).is(PERSON).and(SAM_ACCOUNT_NAME).is(corpId), MAPPER_INSTANTS);
        return ldapPersonList;
    }

    public List<LdapPerson> findByKeyword(String keyword) throws GenericException {
        if (!StringUtils.hasText(keyword)) {
            throw new GenericException("keyword must not empty");
        }
        String fkeyword = String.format("*%s*", keyword);
        OrFilter keywordfFilter = new OrFilter();
        keywordfFilter.or(new LikeFilter(DISPLAY_NAME, fkeyword));
        keywordfFilter.or(new LikeFilter(LDAP_MAIL, fkeyword));
        keywordfFilter.or(new LikeFilter(SAM_ACCOUNT_NAME, fkeyword));
        AndFilter filter = new AndFilter();
        filter.and(IS_PERSON_FILTER);
        filter.and(keywordfFilter);

        List<LdapPerson> ldapPersonList = ldapTemplate.search("", filter.encode(), MAPPER_INSTANTS);
        return ldapPersonList;
    }


    private class PersonAttributesMapper implements AttributesMapper<LdapPerson> {


        public LdapPerson mapFromAttributes(Attributes attrs) throws NamingException {
            LdapPerson person = new LdapPerson();
            if (attrs.get(SAM_ACCOUNT_NAME) != null) {
                person.setSAMAccountName((String) attrs.get(SAM_ACCOUNT_NAME).get());
            }
            if (attrs.get(GIVEN_NAME) != null) {
                person.setFullName((String) attrs.get(GIVEN_NAME).get());
            }
            if (attrs.get(DISPLAY_NAME) != null) {
                String displayName = (String) attrs.get(DISPLAY_NAME).get();
                if (displayNameLength > 0 && displayNameLength < displayName.length()) {
                    String ndisplayName = displayName.substring(0, displayNameLength);
                    log.info(MessageFormat.format("displayName {0} substring(0,{1}) = {2}", displayName, displayNameLength, ndisplayName));
                    person.setDisplayName(ndisplayName);
                } else {
                    person.setDisplayName(displayName);
                }

            }
            if (attrs.get(LDAP_MAIL) != null) {
                String email = (String) attrs.get(LDAP_MAIL).get();
                if (CommonUtil.isNotEmpty(emailMash)) {
                    String masked = email.replace("@", emailMash);
                    log.info(MessageFormat.format("email {0} masked to {1}", email, masked));
                    email = masked;
                }
                person.setEmail(email);
            }
            if (attrs.get(LDAP_TELEPHONE_NUMBER) != null) {
                person.setTel((String) attrs.get(LDAP_TELEPHONE_NUMBER).get());
            }
            if (attrs.get(LDAP_TITLE) != null) {
                String title = (String) attrs.get(LDAP_TITLE).get();
                if (titleLength > 0 && titleLength < title.length()) {
                    String ntitle = title.substring(0, titleLength);
                    log.info(MessageFormat.format("title {0} substring(0,{1}) = {2}", ntitle, titleLength, ntitle));
                    person.setTitle(ntitle);
                } else {
                    person.setTitle(title);
                }

            }
            if (attrs.get(LDAP_DEPARTMENT) != null) {
                String department = (String) attrs.get(LDAP_DEPARTMENT).get();
                if (departmentLength > 0 && departmentLength < department.length()) {
                    String ndepartment = department.substring(0, departmentLength);
                    log.info(MessageFormat.format("displayName {0} substring(0,{1}) = {2}", department, departmentLength, ndepartment));
                    person.setDepartment(ndepartment);
                } else {
                    person.setDepartment(department);
                }
            }
            if (attrs.get(LDAP_DELIVERY_OFFICE_NAME) != null) {
                person.setUnit((String) attrs.get(LDAP_DELIVERY_OFFICE_NAME).get());
            }
            if (attrs.get(LDAP_DELIVERY_OFFICE_NAME) != null) {
                person.setHospital((String) attrs.get(LDAP_DELIVERY_OFFICE_NAME).get());
            }

            return person;
        }
    }

    @Override
    public Health health() {
        if (!isEnable()) {
            return Health.down(new GenericException("Enable=false")).build();
        }
        try {
            findByKeyword("test");
            return Health.up().build();
        } catch (Exception e) {
            return Health.down(e).build();
        }
    }

    public boolean isEnable() {
        return ldapTemplate != null;
    }
}
