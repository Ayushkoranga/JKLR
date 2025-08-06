package org.bisag.JKRevenue.models;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "users", uniqueConstraints = {
		@UniqueConstraint(columnNames = "username"),
		@UniqueConstraint(columnNames = "email")
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class User {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank
	@Size(max = 20)
	private String firstname;

	@NotBlank
	@Size(max = 20)
	private String lastname;

	@NotBlank
	@Size(max = 60)
	private String name;

	private boolean isactive;

	@NotBlank(message = "Mobile number cannot be blank")
	@Pattern(regexp = "^[6-9][0-9]{9}$", message = "Mobile number must be exactly 10 digits and start with 6, 7, 8, or 9")
	@Size(max = 10)
	private String mobile;

	@NotBlank
	@Size(max = 50)
	@Email
	private String email;

	@NotBlank
	@Size(max = 50)
	@Column(unique = true, nullable = false)
	private String username;

	@NotBlank
	@Size(max = 120)
	private String password;

	@NotBlank
	@Size(max = 80)
	@Column(unique = true, nullable = false)
	private String uuid;

	@Column(columnDefinition = "varchar")
	private String profileimage;

	@CreationTimestamp
	@Column(updatable = false)
	private Date createdon;

	@CreationTimestamp
	@Column(updatable = true)
	private Date updatedon;

	@PrePersist
	@PreUpdate
	private void setUuidAndFullNameOnCreate() {
		this.name = String.join(" ", this.firstname, this.lastname).trim();
		this.username = (this.username == null || this.username.isBlank()) ? email : this.username.toLowerCase().trim();

		this.uuid = (this.uuid == null) ? UUID.randomUUID().toString() : this.uuid;

		this.isactive = true;
	}

	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "role_id"))
	private Set<Role> roles = new HashSet<>();

	private Long districtId;
	private Long tehsilId;

}