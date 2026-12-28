package br.com.meuportalmei.application;

import br.com.meuportalmei.api.auth.dto.AuthResponse;
import br.com.meuportalmei.api.auth.dto.LoginRequest;
import br.com.meuportalmei.api.auth.dto.RegisterRequest;
import br.com.meuportalmei.domain.mei.Mei;
import br.com.meuportalmei.domain.mei.MeiRepository;
import br.com.meuportalmei.domain.plan.Subscription;
import br.com.meuportalmei.domain.plan.SubscriptionRepository;
import br.com.meuportalmei.domain.user.User;
import br.com.meuportalmei.domain.user.UserRepository;
import br.com.meuportalmei.security.JwtService;
import br.com.meuportalmei.security.UserPrincipal;
import br.com.meuportalmei.shared.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final MeiRepository meiRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            MeiRepository meiRepository,
            SubscriptionRepository subscriptionRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.meiRepository = meiRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ApiException("EMAIL_ALREADY_EXISTS", "E-mail já cadastrado", HttpStatus.CONFLICT);
        }

        User user = new User();
        user.setEmail(email);
        user.setName(request.name().trim());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setActive(true);
        userRepository.save(user);

        Mei mei = new Mei();
        mei.setOwnerUserId(user.getId());
        mei.setLegalName(request.name().trim());
        mei.setEmail(email);
        meiRepository.save(mei);

        Subscription subscription = new Subscription();
        subscription.setMeiId(mei.getId());
        subscription.setPlanCode("FREE");
        subscription.setStatus("ACTIVE");
        subscriptionRepository.save(subscription);

        UserPrincipal principal = new UserPrincipal(
                user.getId(), mei.getId(), user.getEmail(), user.getPasswordHash(), true, "FREE");
        return buildAuthResponse(principal);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ApiException("INVALID_CREDENTIALS", "Credenciais inválidas", HttpStatus.UNAUTHORIZED));

        if (!user.isActive() || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ApiException("INVALID_CREDENTIALS", "Credenciais inválidas", HttpStatus.UNAUTHORIZED);
        }

        Mei mei = meiRepository.findByOwnerUserId(user.getId())
                .orElseThrow(() -> new ApiException("MEI_NOT_FOUND", "Perfil MEI não encontrado", HttpStatus.INTERNAL_SERVER_ERROR));

        String planCode = subscriptionRepository
                .findFirstByMeiIdAndStatusOrderByStartedAtDesc(mei.getId(), "ACTIVE")
                .map(Subscription::getPlanCode)
                .orElse("FREE");

        UserPrincipal principal = new UserPrincipal(
                user.getId(), mei.getId(), user.getEmail(), user.getPasswordHash(), true, planCode);
        return buildAuthResponse(principal);
    }

    private AuthResponse buildAuthResponse(UserPrincipal principal) {
        String token = jwtService.generateToken(principal);
        return new AuthResponse(
                token,
                "Bearer",
                jwtService.getExpirationMs() / 1000,
                principal.getUserId(),
                principal.getMeiId()
        );
    }
}
