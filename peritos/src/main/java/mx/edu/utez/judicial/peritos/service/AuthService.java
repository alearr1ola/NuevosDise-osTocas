package mx.edu.utez.judicial.peritos.service;

import java.time.Duration;
import java.util.Optional;
import mx.edu.utez.judicial.peritos.dao.PeritosDaos;
import mx.edu.utez.judicial.peritos.dao.UserDao;
import mx.edu.utez.judicial.peritos.model.SignInResult;
import mx.edu.utez.judicial.peritos.model.UserAccount;

public class AuthService {

    private static final String PLACEHOLDER_HASH = PasswordHasher.hash("placeholder");
    private static final long SECONDS_PER_MINUTE = 60;

    private final UserDao userDao;
    private final LoginAttemptTracker attemptTracker;

    public AuthService() {
        this(PeritosDaos.users(), LoginAttemptTracker.getInstance());
    }

    public AuthService(UserDao userDao, LoginAttemptTracker attemptTracker) {
        this.userDao = userDao;
        this.attemptTracker = attemptTracker;
    }

    public SignInResult signIn(String email, String password) {
        if (email == null || password == null) {
            return SignInResult.invalidCredentials();
        }
        Optional<Duration> lock = attemptTracker.remainingLock(email);
        if (lock.isPresent()) {
            return locked(lock.get());
        }
        Optional<UserAccount> account = userDao.findByEmail(email);
        String storedHash = account.map(UserAccount::passwordHash).orElse(PLACEHOLDER_HASH);
        if (!PasswordHasher.matches(password, storedHash) || account.isEmpty()) {
            attemptTracker.recordFailure(email);
            return attemptTracker.remainingLock(email)
                .map(AuthService::locked)
                .orElseGet(SignInResult::invalidCredentials);
        }
        attemptTracker.reset(email);
        if (!account.get().active()) {
            return SignInResult.inactiveAccount();
        }
        return SignInResult.signedIn(account.get().user());
    }

    public boolean isActive(long userId) {
        return userDao.findById(userId).map(UserAccount::active).orElse(false);
    }

    private static SignInResult locked(Duration remaining) {
        return SignInResult.locked(Math.ceilDiv(remaining.toSeconds(), SECONDS_PER_MINUTE));
    }
}
