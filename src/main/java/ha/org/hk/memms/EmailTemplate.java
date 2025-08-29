package ha.org.hk.memms;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Getter
@Setter
@Entity
@Table(name = "email_template")
public class EmailTemplate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "template_id", nullable = false)
    private Integer id;

    @Size(max = 200)
    @NotNull
    @Column(name = "email_title", nullable = false, length = 200)
    private String emailTitle;

    @Size(max = 2000)
    @NotNull
    @Column(name = "email_body", nullable = false, length = 2000)
    private String emailBody;

}