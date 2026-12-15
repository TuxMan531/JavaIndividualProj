package edu.matc.auth;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** only need the id token from the cognito response */
@JsonIgnoreProperties(ignoreUnknown = true)
public class TokenResponse {

    @JsonProperty("id_token")
    private String idToken;

    /** @return the id token */
    public String getIdToken() {
        return idToken;
    }
}
