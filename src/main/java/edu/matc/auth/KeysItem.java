package edu.matc.auth;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** one public key from the user pool, just the parts needed to check a token signature */
@JsonIgnoreProperties(ignoreUnknown = true)
public class KeysItem {

    @JsonProperty("kid")
    private String kid;

    @JsonProperty("n")
    private String n;

    @JsonProperty("e")
    private String e;

    /** @return the key id */
    public String getKid() {
        return kid;
    }

    /** @return the rsa modulus, base64url */
    public String getN() {
        return n;
    }

    /** @return the rsa exponent, base64url */
    public String getE() {
        return e;
    }
}
