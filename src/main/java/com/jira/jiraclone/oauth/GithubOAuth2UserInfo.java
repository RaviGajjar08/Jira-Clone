package com.jira.jiraclone.oauth;

import java.util.Map;

public class GithubOAuth2UserInfo
        extends OAuth2UserInfo {

    public GithubOAuth2UserInfo(
            Map<String, Object> attributes
    ) {
        super(attributes);
    }

    @Override
    public String getId() {
        return String.valueOf(
                attributes.get("id")
        );
    }

    @Override
    public String getName() {

        String name =
                (String) attributes.get("name");

        if (name == null) {
            name =
                    (String) attributes.get("login");
        }

        return name;
    }

    @Override
    public String getEmail() {
        return (String) attributes.get("email");
    }
}