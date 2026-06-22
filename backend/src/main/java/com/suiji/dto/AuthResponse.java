package com.suiji.dto;

/** 注册/登录响应体。token 此处简化为用户 id 字符串，生产应使用 JWT。 */
public class AuthResponse {
    private Long id;
    private String username;
    private String nickname;
    private String token;

    public AuthResponse(Long id, String username, String nickname, String token) {
        this.id = id;
        this.username = username;
        this.nickname = nickname;
        this.token = token;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
}
