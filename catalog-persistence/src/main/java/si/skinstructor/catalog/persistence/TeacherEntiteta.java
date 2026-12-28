package si.skinstructor.catalog.persistence;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

@Entity
@Table(name = "teachers")
public class TeacherEntiteta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @NotBlank
    @Size(min = 2, max = 50)
    @Column(nullable = false, length = 50)
    public String name;

    @NotBlank
    @Size(min = 2, max = 50)
    @Column(nullable = false, length = 50)
    public String surname;

    @NotBlank
    @Column(nullable = false)
    public String resort;

    @NotNull
    @Min(0)
    @Column(name = "price_per_hour", nullable = false)
    public Double pricePerHour;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "teacher_languages", joinColumns = @JoinColumn(name = "teacher_id"))
    @Column(name = "language", nullable = false)
    public List<String> languages;

    @NotBlank
    @Column(name = "license_level", nullable = false, length = 20)
    public String licenseLevel;

    @Size(max = 2000)
    @Column(length = 2000)
    public String bio;

    @NotBlank
    @Email
    @Column(name = "contact_email", nullable = false, unique = true)
    public String contactEmail;
}