package com.suiji.app.model;

/** 登录/注册与解析相关的请求/响应模型集合。 */
public class AuthModels {

    public static class AuthRequest {
        public String username;
        public String password;
        public AuthRequest(String username, String password) {
            this.username = username;
            this.password = password;
        }
    }

    public static class AuthResponse {
        public Long id;
        public String username;
        public String nickname;
        public String token;
    }

    public static class ParseRequest {
        public String text;
        public ParseRequest(String text) { this.text = text; }
    }
}
