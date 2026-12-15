package edu.matc.auth;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/** the public keys for my cognito user pool, from its jwks.json */
public class Keys {

    @JsonProperty("keys")
    private List<KeysItem> keys;

    /** @return the keys, a pool has more than one */
    public List<KeysItem> getKeys() {
        return keys;
    }
}
