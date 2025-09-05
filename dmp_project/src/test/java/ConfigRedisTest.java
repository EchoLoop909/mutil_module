import bkav.com.springboot.config.ConfigRedis;
import bkav.com.springboot.repository.SettingRepository;
import org.junit.jupiter.api.Test; // JUnit 5
import org.mockito.Mockito;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

class ConfigRedisTest {

    @Test
    void redisConnectionFactoryHandlesMissingSetting() {
        SettingRepository repository = Mockito.mock(SettingRepository.class);
        when(repository.findByName("LogDebug")).thenReturn(null);

        ConfigRedis config = new ConfigRedis();
        ReflectionTestUtils.setField(config, "settingRepository", repository);
        ReflectionTestUtils.setField(config, "redisHost", "localhost");
        ReflectionTestUtils.setField(config, "redisPort", 6379);

        LettuceConnectionFactory factory = config.redisConnectionFactory();
        assertNotNull(factory);
    }
}
