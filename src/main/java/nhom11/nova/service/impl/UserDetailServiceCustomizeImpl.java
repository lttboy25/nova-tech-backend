package nhom11.nova.service.impl;

import lombok.RequiredArgsConstructor;
import nhom11.nova.repository.UserRepository;
import nhom11.nova.service.UserDetailServiceCustomize;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserDetailServiceCustomizeImpl implements UserDetailsService, UserDetailServiceCustomize {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Email dose not exist: " + email));
    }
}