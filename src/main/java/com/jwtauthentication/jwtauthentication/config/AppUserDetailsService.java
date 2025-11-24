package com.jwtauthentication.jwtauthentication.config;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.jwtauthentication.jwtauthentication.model.AppUser;
import com.jwtauthentication.jwtauthentication.repo.AppUserRepository;

@Service
public class AppUserDetailsService implements UserDetailsService {

	private final AppUserRepository userRepository;

	public AppUserDetailsService(AppUserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		try {
			//need to replace the user with whatever the app user table we define in the Database
			AppUser user = userRepository.findByUsername(username)
					.orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

			return User.builder().username(user.getUsername()).password(user.getPassword())
					.roles(user.getRoles().split(",")).build();

		} catch (UsernameNotFoundException e) {
			// Re-throw exactly as Spring expects
			throw e;

		} catch (Exception e) {
			// Catch unexpected errors (DB issues, null pointers, etc.)
			throw new UsernameNotFoundException("Error loading user: " + username, e);
		}
	}

}
