package org.bisag.JKRevenue.payload.response;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserInfoResponse {
	private String accessToken;
	private String username;
	private String email;
	private String maskedEmail;
	private String name;
	private String mobile;
	private String profileImage;
	private String refreshToken;
	private List<String> roles;
	private boolean isDashboardVisible;

	public UserInfoResponse(String accessToken, String username, String email, String maskedEmail, String name, String mobile, String profileImage,
			 List<String> roles, String refreshToken,boolean isDashboardVisible) {
		this.accessToken = accessToken;
		this.username = username;
		this.email = email;
		this.maskedEmail = maskedEmail;
		this.name = name;
		this.mobile = mobile;
		this.profileImage = profileImage;
		this.roles = roles;
		this.refreshToken = refreshToken;
		this.isDashboardVisible=isDashboardVisible;
	}
}
