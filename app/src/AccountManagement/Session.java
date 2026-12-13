package AccountManagement;

import java.time.LocalDateTime;

/** Created by AccountManager.authenticate when a user logs in; ended by endSession. */
public class Session {
    private final User user;
    private final LocalDateTime startedAt;

    public Session(User user) {
        this.user = user;
        this.startedAt = LocalDateTime.now();
    }

    public User getUser() { return user; }
    public LocalDateTime getStartedAt() { return startedAt; }
}
