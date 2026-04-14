package com.ptit.clone.security;

import com.ptit.clone.entity.Driver;
import com.ptit.clone.repository.DriverRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final DriverRepository driverRepository;

    public UserDetailsServiceImpl(DriverRepository driverRepository) {
        this.driverRepository = driverRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Driver driver = driverRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Driver not found: " + username));

        return new User(
                driver.getUsername(),
                driver.getPassword(),
                List.of(new SimpleGrantedAuthority("ROLE_DRIVER"))
        );
    }
}
