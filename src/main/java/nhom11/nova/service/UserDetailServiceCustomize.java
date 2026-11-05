package nhom11.nova.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

public interface UserDetailServiceCustomize {
    UserDetails loadUserByUsername(String email) throws UsernameNotFoundException;
}
