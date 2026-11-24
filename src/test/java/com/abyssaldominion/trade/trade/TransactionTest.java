package com.abyssaldominion.trade.trade;

import com.abyssaldominion.trade.AbyssalTradePlugin;
import com.abyssaldominion.trade.data.*;
import com.abyssaldominion.trade.hooks.EconomyHook;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.Material;
import com.abyssaldominion.trade.TestItems;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.util.UUID;
import java.util.logging.Logger;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TransactionTest {
    @TempDir Path folder;
    AbyssalTradePlugin plugin;
    Player player;
    EconomyHook economy;
    TradeManager manager;
    PlayerData data;
    Trade trade;
    ItemStack[] storage;
    @BeforeEach void setup() {
        plugin = mock(AbyssalTradePlugin.class);
        player = mock(Player.class);
        economy = mock(EconomyHook.class);
        when(plugin.getDataFolder()).thenReturn(folder.toFile());
        when(plugin.getConfig()).thenReturn(new YamlConfiguration());
        when(plugin.getLogger()).thenReturn(Logger.getLogger("trade-test"));
        when(plugin.economy()).thenReturn(economy);
        when(player.getUniqueId()).thenReturn(UUID.fromString("00000000-0000-0000-0000-000000000001"));
        when(player.hasPermission("abyssaldominion.use")).thenReturn(true);
        when(player.getName()).thenReturn("Tester");
        storage = new ItemStack[36];
        PlayerInventory inventory = TestItems.inventory(storage);
        when(player.getInventory()).thenReturn(inventory);
        data = new PlayerData(player.getUniqueId());
        PlayerDataStore store = mock(PlayerDataStore.class);
        when(plugin.playerData()).thenReturn(store);
        when(store.get(player)).thenReturn(data);
        manager = new TradeManager(plugin);
        trade = new Trade("test");
        manager.put(trade);
        TradeReward reward = TradeReward.of(TradeReward.Type.EXPERIENCE);
        reward.setAmount(1);
        trade.getRewards().add(reward);
    }
    TradeCost expCost(int amount) {
        TradeCost cost = TradeCost.of(TradeCost.Type.EXPERIENCE);
        cost.setAmount(amount); trade.getCosts().add(cost); return cost;
    }
    TradeCost moneyCost(double amount) {
        TradeCost cost = TradeCost.of(TradeCost.Type.MONEY);
        cost.setMoney(amount); trade.getCosts().add(cost); return cost;
    }
    @Test void duplicateMoneyCostsAreAggregatedBeforeWithdrawal() {
        when(economy.available()).thenReturn(true);
        when(economy.balance(player)).thenReturn(10.0);
        when(economy.withdraw(eq(player), anyDouble())).thenReturn(true);
        moneyCost(7); moneyCost(7);
        assertEquals(TradeManager.Result.CANNOT_AFFORD, manager.execute(player, trade).result());
        verify(economy, never()).withdraw(any(), anyDouble());
    }
    @Test void overlappingItemCostsNeverPartiallyConsumeOrWithdraw() {
        when(economy.available()).thenReturn(true);
        when(economy.balance(player)).thenReturn(100.0);
        when(economy.withdraw(eq(player), anyDouble())).thenReturn(true);
        moneyCost(5);
        storage[0] = TestItems.stack(TestItems.material("DIAMOND"), 10);
        for (int i=0; i<2; i++) {
            TradeCost cost = TradeCost.of(TradeCost.Type.ITEM);
            cost.setItem(storage[0]); cost.setAmount(7); trade.getCosts().add(cost);
        }
        assertEquals(TradeManager.Result.CANNOT_AFFORD, manager.execute(player, trade).result());
        assertEquals(10, storage[0].getAmount());
        verify(economy, never()).withdraw(any(), anyDouble());
    }
    @Test void refusedWithdrawalDoesNotConsumeEarlierItemOrExperienceCosts() {
        when(player.getLevel()).thenReturn(20);
        when(economy.available()).thenReturn(true);
        when(economy.balance(player)).thenReturn(100.0);
        expCost(5); moneyCost(10);
        assertEquals(TradeManager.Result.CANNOT_AFFORD, manager.execute(player, trade).result());
        verify(player, never()).giveExpLevels(anyInt());
        assertEquals(0, data.uses("test"));
    }
    @Test void refusedMoneyRewardRefundsWithdrawalAndDoesNotCommitUse() {
        when(economy.available()).thenReturn(true);
        when(economy.balance(player)).thenReturn(100.0);
        when(economy.withdraw(player, 10)).thenReturn(true);
        when(economy.deposit(player, 10)).thenReturn(true);
        moneyCost(10);
        trade.getRewards().clear();
        TradeReward reward = TradeReward.of(TradeReward.Type.MONEY);
        reward.setMoney(4); trade.getRewards().add(reward);
        assertNotEquals(TradeManager.Result.SUCCESS, manager.execute(player, trade).result());
        verify(economy).deposit(player, 10);
        assertEquals(0, data.uses("test"));
        verify(player.getInventory(), never()).setStorageContents(any());
    }
    @Test void duplicateExperienceCostsAreAggregatedBeforeAnyMutation() {
        when(player.getLevel()).thenReturn(10);
        expCost(7); expCost(7);
        assertEquals(TradeManager.Result.CANNOT_AFFORD, manager.execute(player, trade).result());
        verify(player, never()).giveExpLevels(anyInt());
        assertEquals(0, data.uses("test"));
    }
}
