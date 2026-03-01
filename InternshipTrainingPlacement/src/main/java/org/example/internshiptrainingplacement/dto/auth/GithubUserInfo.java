package org.example.internshiptrainingplacement.dto.auth;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class GithubUserInfo {

    private String id;
    private String login;
    private String email;
    private String name;

    @JsonProperty("avatar_url")
    private String avatarUrl;
}
