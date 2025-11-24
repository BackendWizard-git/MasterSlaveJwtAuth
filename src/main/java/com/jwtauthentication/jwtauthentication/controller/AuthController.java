package com.jwtauthentication.jwtauthentication.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jwtauthentication.jwtauthentication.common.Response;
import com.jwtauthentication.jwtauthentication.config.AppUserDetailsService;
import com.jwtauthentication.jwtauthentication.config.JwtService;
import com.jwtauthentication.jwtauthentication.model.AppUser;
import com.jwtauthentication.jwtauthentication.repo.AppUserRepository;

@RestController
@RequestMapping("/auth")
public class AuthController {

	@Autowired
	private JwtService jwtService;

	@Autowired
	private AuthenticationManager authenticationManager;

	@Autowired
	private AppUserDetailsService userDetailsService;

	@Autowired
	private AppUserRepository userRepository;

	public AuthController(AuthenticationManager authenticationManager, AppUserDetailsService userDetailsService,
			JwtService jwtService) {
		this.authenticationManager = authenticationManager;
		this.userDetailsService = userDetailsService;
		this.jwtService = jwtService;
	}

	@PostMapping("/login")
	public ResponseEntity<Map<String, String>> login(@RequestBody Map<String, String> body) {
		Map<String, String> tokens = new HashMap<>();
		try {
			String username = body.get("username");
			String password = body.get("password");

			Authentication auth = authenticationManager
					.authenticate(new UsernamePasswordAuthenticationToken(username, password));

			UserDetails user = (UserDetails) auth.getPrincipal();

			String accessToken = jwtService.generateToken(user);
			String refreshToken = jwtService.generateRefreshToken(user);

			tokens.put("access_token", accessToken);
			tokens.put("refresh_token", refreshToken);
			tokens.put("token_type", "Bearer");
			tokens.put("expires_in", String.valueOf(2 * 60 * 90));

		} catch (AuthenticationException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return ResponseEntity.ok(tokens);

	}

	@PostMapping("/validateUserToken")
	public ResponseEntity<?> validateToken(@RequestParam String token) {

		Map<String, Object> response = new HashMap<>();

		try {
			// 1) Extract username from token
			String username = jwtService.extractUsername(token);

			// 2) Load user from DB
			UserDetails user = userDetailsService.loadUserByUsername(username);

			// 3) Validate token
			boolean isValid = jwtService.isTokenValid(token, user);

			if (!isValid) {
				response.put("valid", false);
				response.put("message", "Invalid or expired token");
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
			}

			// 4) Return user details
			response.put("valid", true);
			response.put("username", user.getUsername());
			response.put("userId", user.getAuthorities());
			response.put("roles", user.getAuthorities());
			response.put("message", "Token is valid");
			return ResponseEntity.ok(response);

		} catch (Exception e) {
			e.printStackTrace();
			response.put("valid", false);
			response.put("message", "Invalid token format");
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
		}
	}

	@PostMapping("/isAuthnticated")
	public ResponseEntity<Response<String>> isAuthnticated(
			@AuthenticationPrincipal org.springframework.security.core.userdetails.User user) {
		Response<String> response = new Response<String>();
		try {
			if (StringUtils.isNotEmpty(user.getUsername())) {
				System.out.println("The user from which request is being coming is: " + user.getUsername());
				response.withStatus(1);
				response.withMessage("User is valid");
			} else {
				response.withStatus(2);
				response.withMessage("User is not valid");
			}
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
		}
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@GetMapping("/readCheck")
	public List<AppUser> getAllUsers() {
		return userRepository.findAll();
	}

}
