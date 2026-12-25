package dev.matheuscruz.infra.phone;

import dev.matheuscruz.domain.User;
import dev.matheuscruz.domain.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Proves that a phone number belongs to the account that claims it: the app shows a code to the signed-in user, who
 * sends it to the bot from that number.
 */
@ApplicationScoped
public class PhoneVerification {

    private static final Duration VALIDITY = Duration.ofMinutes(15);
    private static final Pattern MESSAGE = Pattern.compile("\\s*tallyo\\s+(\\d{6})\\s*", Pattern.CASE_INSENSITIVE);

    final UserRepository userRepository;
    final SecureRandom random = new SecureRandom();

    public PhoneVerification(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Returns the message that the user must send to the bot.
     */
    public String start(User user) {
        String code = "%06d".formatted(random.nextInt(1_000_000));
        user.startPhoneVerification(code, VALIDITY);
        return "tallyo " + code;
    }

    /**
     * Extracts the code when the message is a verification message.
     */
    public Optional<String> codeFrom(String message) {
        if (message == null) {
            return Optional.empty();
        }
        Matcher matcher = MESSAGE.matcher(message);
        return matcher.matches() ? Optional.of(matcher.group(1)) : Optional.empty();
    }

    /**
     * Links the sender's number to the account that issued the code. If an older account had the number, it loses it:
     * the sender has just shown who holds the number now.
     */
    @Transactional
    public boolean confirm(String sender, String code) {
        Optional<User> claimant = userRepository.findByPendingPhoneNumber(sender).stream()
                .filter(user -> user.acceptsPhoneVerificationCode(code)).findFirst();

        claimant.ifPresent(user -> {
            userRepository.findByPhoneNumber(sender).ifPresent(User::releasePhoneNumber);
            // the unique constraint requires the release to reach the database first
            userRepository.flush();
            user.confirmPendingPhoneNumber();
        });

        return claimant.isPresent();
    }
}
