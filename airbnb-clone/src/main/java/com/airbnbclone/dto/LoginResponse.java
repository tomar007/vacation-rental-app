package com.airbnbclone.dto;

public record LoginResponse (// to store the jwt token once login is successful
                             String accessToken) {

    public  static LoginResponse from(String accessToken){
        return new LoginResponse(accessToken
        );
    }

}
