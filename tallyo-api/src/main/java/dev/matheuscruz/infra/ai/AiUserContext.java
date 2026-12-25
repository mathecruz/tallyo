package dev.matheuscruz.infra.ai;

import jakarta.enterprise.context.RequestScoped;

/**
 * The user whose message is being handled. AI tools read it from here, never from an argument that the model fills in.
 */
@RequestScoped
public class AiUserContext {

    private String userId;

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String requireUserId() {
        if (userId == null) {
            throw new IllegalStateException("No user is bound to this AI request");
        }
        return userId;
    }
}
