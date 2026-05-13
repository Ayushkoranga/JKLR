package org.bisag.JKRevenue.models;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.bisag.JKRevenue.models.enums.Locale;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@EntityListeners(org.bisag.JKRevenue.utils.UserEntityListener.class)
@Table(name = "users", uniqueConstraints = {
		@UniqueConstraint(columnNames = "username"),
		@UniqueConstraint(columnNames = "uuid")
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@JsonIgnoreProperties({ "hibernateLazyInitializer", "handler" })
public class User {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank
	@Size(max = 20)
	@Column(nullable = false)
	private String firstname;

	@Size(max = 20)
	private String middlename;

	@NotBlank
	@Size(max = 20)
	@Column(nullable = false)
	private String lastname;

	@Size(max = 60)
	private String name;

	@Column(nullable = false)
	private Boolean isactive = true;

	@NotBlank(message = "Mobile number cannot be blank")
	@Pattern(regexp = "^[6-9][0-9]{9}$", message = "Mobile number must be exactly 10 digits and start with 6, 7, 8, or 9")
	@Size(max = 10)
	@Column(length = 10, nullable = false)
	private String mobile;

	@NotBlank
	@Size(max = 50)
	@Email(message = "Email should be valid")
	@Column(nullable = false)
	private String email;

	@NotBlank
	@Size(max = 50)
	@Email(message = "Masked Email should be valid")
	@Column(nullable = false)
	private String maskedEmail;

	@NotBlank
	@Size(max = 50)
	@Column(unique = true, nullable = false)
	private String username;

	@NotBlank
	@Size(min = 6, max = 120)
	@JsonIgnore
	@Column(nullable = false)
	private String password;

	@Column(unique = true, nullable = false, updatable = false)
	private UUID uuid;

	@Column
	private Long districtId;

	@Column
	private Long tehsilId;

	// @Column(name = "village_id", columnDefinition = "bigint[]")
	// private Long[] villageId;

	// @Column
	// private Long villageId;

	@NotNull
	@Column(nullable = false)
	private Long creatorId;

	@Column(nullable = true)
	private Long updaterId;

	@Column(columnDefinition = "varchar")
	private String profileimage;

	@CreationTimestamp
	@Column(updatable = false)
	private Date createdon;

	@UpdateTimestamp
	@Column(updatable = true)
	private Date updatedon;

	@Column(nullable = false)
	private Boolean emailVerified = false;

	@Column(nullable = false)
	private Boolean mobileVerified = false;

	@Enumerated(EnumType.STRING)
	@Column(length = 2, nullable = false)
	private Locale locale;

	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "role_id"))
	private Set<Role> roles = new HashSet<>();

	@OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
	@JoinColumn(name = "user_id")
	private Set<AssignedVillage> assignedVillages = new HashSet<>();

	@Column(nullable = false)
	private boolean isDashboardVisible = true;

	@Column(nullable = false)
	private String userScope = "";

	@Column(nullable = false)
	private boolean profileUpdated = false;

	@PrePersist
	@PreUpdate
	private void setDefaults() {
		this.name = String.join(" ",
				this.firstname != null ? this.firstname.trim() : "",
				this.middlename != null ? this.middlename.trim() : "",
				this.lastname != null ? this.lastname.trim() : "").trim();

		this.username = (this.username == null || this.username.isBlank()) ? this.email.toLowerCase().trim()
				: this.username.toLowerCase().trim();

		this.uuid = (this.uuid == null) ? UUID.randomUUID() : this.uuid;

		if (this.locale == null) {
			this.locale = Locale.EN;
		}

		this.email = this.email.trim().toLowerCase();

		this.maskedEmail = this.maskedEmail != null ? this.maskedEmail : this.email.trim().toLowerCase();

		this.creatorId = this.creatorId != null ? this.creatorId : 0L;
	}
}
