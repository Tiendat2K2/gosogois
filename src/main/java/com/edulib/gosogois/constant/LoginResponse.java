package com.edulib.gosogois.constant;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;

@Setter
@Getter
@Builder(access = AccessLevel.PUBLIC)
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    private String accessToken;  // Token trả về cho client
    @JsonIgnore
    private String refreshToken;
}
