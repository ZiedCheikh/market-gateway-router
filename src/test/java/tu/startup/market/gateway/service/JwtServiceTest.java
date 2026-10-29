package tu.startup.market.gateway.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.util.ReflectionTestUtils;

class JwtServiceTest {

    @Test
    void shouldDelegateToJwtDecoder() {
        final JwtDecoder decoder = mock(JwtDecoder.class);
        final Jwt jwt = new Jwt("t", Instant.now(), Instant.now().plusSeconds(60),
                Map.of("alg", "none"), Map.of("sub", "user"));
        when(decoder.decode("t")).thenReturn(jwt);

        final JwtService service = new JwtService();
        ReflectionTestUtils.setField(service, "jwtDecoder", decoder);

        assertThat(service.decodeJwt("t")).isEqualTo(jwt);
    }

    @Test
    void shouldWrapJwtExceptionAsRuntimeException() {
        final JwtDecoder decoder = mock(JwtDecoder.class);
        when(decoder.decode("bad")).thenThrow(new BadJwtException("invalid"));

        final JwtService service = new JwtService();
        ReflectionTestUtils.setField(service, "jwtDecoder", decoder);

        assertThatThrownBy(() -> service.decodeJwt("bad"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Invalid JWT token");
    }
}

