package nhom11.nova.user.service;

import lombok.RequiredArgsConstructor;
import nhom11.nova.auth.dto.response.Response;
import nhom11.nova.entity.User;
import nhom11.nova.repository.UserRepository;
import nhom11.nova.user.dto.UserProfileResponse;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public Response<UserProfileResponse> myProfile() {
        SecurityContext sch =  SecurityContextHolder.getContext();

        Jwt jwt = (Jwt) sch.getAuthentication().getPrincipal();

        String email = jwt.getSubject();

        User userFinded = userRepository.findByEmail(email).orElseThrow(
                () -> new RuntimeException("User not found")
        );

        if(userFinded!=null){
            return Response.<UserProfileResponse>builder()
                    .code(200)
                    .message("")
                    .result(
                            UserProfileResponse
                                    .builder()
                                    .email(userFinded.getEmail())
                                    .username(userFinded.getUsername())
                                    .phone(userFinded.getPhone())
                                    .fullName(userFinded.getFullName())
                                    .address(userFinded.getAddress())
                                    .role(userFinded.getRole())
                                    .createAt(userFinded.getCreatedAt())
                                    .build()
                    )
                    .build();
        }
            return Response.<UserProfileResponse>builder()
                    .code(404)
                    .message("User not found")
                    .result(null)
                    .build();


    }
}
