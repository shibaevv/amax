package au.com.totemsoft.amax.model;

import org.apache.commons.lang3.StringUtils;
import org.hibernate.annotations.NaturalId;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(onlyExplicitlyIncluded = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "tag")
public class Tag implements Comparable<Tag> {

    public static final String WILDCARD_TAG = "[ALL]";
    //public static final String WILDCARD_TAG_REPLACE = "[?]";

    @EqualsAndHashCode.Include
    @ToString.Include
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tag_id")
    private Long id;

    //@NotNull
    @NaturalId
    @Column(name = "tag_type_id")
    private Integer tagTypeId;

    // TODO: remove this dependency
    // Generation of HibernateProxy instances at runtime is not allowed when the configured BytecodeProvider is 'none';
    // your model requires a more advanced BytecodeProvider to be enabled.
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "tag_type_id", insertable = false, updatable = false)
    private TagType tagType;

    @ToString.Include
    //@NotBlank
    @NaturalId(mutable = true)
    @Column(name = "tag_name")
    private String name;

    //@NotBlank
    @Column(name = "tag_title")
    private String title;

    @Transient
    public String getKey() {
        return name.replace('/', '_');
    }

    @Transient
    public String getLabel() {
        return StringUtils.isBlank(title) ? name : title;
    }

    public boolean hasWildcard() {
        return WILDCARD_TAG.equals(name);
    }

    @Override
    public int compareTo(Tag t) {
        return name.compareToIgnoreCase(t.name);
    }

}
