/**
 * Token拦截器，校验Authorization头中的Bearer令牌并设置请求用户上下文
 */
package com.backmore.healthmonitor.security;

import com.backmore.healthmonitor.model.UserSession;
import com.backmore.healthmonitor.repository.UserSessionRepository;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Optional;

@Component
public class TokenAuthInterceptor implements HandlerInterceptor {
    private final UserSessionRepository userSessionRepository;

    public TokenAuthInterceptor(UserSessionRepository userSessionRepository) {
        this.userSessionRepository = userSessionRepository;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String path = request.getRequestURI();
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        if (path.startsWith("/api/auth")) {
            return true;
        }
        String auth = request.getHeader("Authorization");
        if (auth != null && auth.startsWith("Bearer ")) {
            String token = auth.substring(7);
            Optional<UserSession> session = userSessionRepository.findByToken(token);
            if (session.isPresent()) {
                RequestUserHolder.set(session.get().getUser().getId());
                return true;
            }
        }
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        return false;
    }
}
