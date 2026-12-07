package com.abyssaldominion.trade;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DefaultTradesResourceTest {
    @Test
    void cleanInstallHasEmptyBundledTradesSection() throws Exception {
        try (InputStream resource = AbyssalTradePlugin.class.getResourceAsStream("/trades.yml")) {
            assertNotNull(resource, "saveResource requires a bundled trades.yml");
            var yaml = YamlConfiguration.loadConfiguration(new InputStreamReader(resource, StandardCharsets.UTF_8));
            var trades = yaml.getConfigurationSection("trades");
            assertNotNull(trades, "Default trades.yml must declare the trades section");
            assertTrue(trades.getKeys(false).isEmpty(), "A clean install must not enable sample trades");
        }
    }
}
