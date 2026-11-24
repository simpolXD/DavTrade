/*
 * Decompiled with CFR 0.152.
 */
package com.abyssaldominion.trade.gui;

import com.abyssaldominion.trade.trade.TradeCost;
import com.abyssaldominion.trade.trade.TradeReward;
import java.util.Locale;

public final class EditorInput {
    private EditorInput() {
    }

    public static TradeCost parseCost(String input) {
        String[] parts = EditorInput.splitType(input);
        String type = parts[0];
        String rest = parts[1];
        TradeCost cost = new TradeCost();
        switch (type) {
            case "money": 
            case "coins": {
                cost.setType(TradeCost.Type.MONEY);
                cost.setMoney(EditorInput.parseMoney(rest));
                break;
            }
            case "exp": 
            case "experience": 
            case "level": 
            case "levels": 
            case "xp": {
                cost.setType(TradeCost.Type.EXPERIENCE);
                cost.setAmount(EditorInput.parseInt(rest));
                break;
            }
            case "oraxen": {
                cost.setType(TradeCost.Type.ORAXEN);
                String[] tokens = EditorInput.idAndAmount(rest);
                cost.setId(tokens[0]);
                cost.setAmount(EditorInput.parseInt(tokens[1]));
                break;
            }
            case "eco": 
            case "ecoitem": 
            case "eco_item": {
                cost.setType(TradeCost.Type.ECOITEM);
                String[] tokens = EditorInput.idAndAmount(rest);
                cost.setId(tokens[0]);
                cost.setAmount(EditorInput.parseInt(tokens[1]));
                break;
            }
            case "ecoarmor": 
            case "eco_armor": 
            case "armor": {
                cost.setType(TradeCost.Type.ECOARMOR);
                EditorInput.applyArmor(cost, rest);
                break;
            }
            case "cratekey": 
            case "crate_key": 
            case "key": 
            case "crate": {
                cost.setType(TradeCost.Type.CRATE_KEY);
                String[] tokens = EditorInput.idAndAmount(rest);
                cost.setId(tokens[0]);
                cost.setAmount(EditorInput.parseInt(tokens[1]));
                break;
            }
            default: {
                throw new IllegalArgumentException("Unknown cost type: " + type);
            }
        }
        return cost;
    }

    public static TradeReward parseReward(String input) {
        String[] parts = EditorInput.splitType(input);
        String type = parts[0];
        String rest = parts[1];
        TradeReward reward = new TradeReward();
        switch (type) {
            case "money": 
            case "coins": {
                reward.setType(TradeReward.Type.MONEY);
                reward.setMoney(EditorInput.parseMoney(rest));
                break;
            }
            case "command": 
            case "cmd": {
                reward.setType(TradeReward.Type.COMMAND);
                reward.setCommand(rest);
                break;
            }
            case "exp": 
            case "experience": 
            case "level": 
            case "levels": 
            case "xp": {
                reward.setType(TradeReward.Type.EXPERIENCE);
                reward.setAmount(EditorInput.parseInt(rest));
                break;
            }
            case "oraxen": {
                reward.setType(TradeReward.Type.ORAXEN);
                String[] tokens = EditorInput.idAndAmount(rest);
                reward.setId(tokens[0]);
                reward.setAmount(EditorInput.parseInt(tokens[1]));
                break;
            }
            case "eco": 
            case "ecoitem": 
            case "eco_item": {
                reward.setType(TradeReward.Type.ECOITEM);
                String[] tokens = EditorInput.idAndAmount(rest);
                reward.setId(tokens[0]);
                reward.setAmount(EditorInput.parseInt(tokens[1]));
                break;
            }
            case "ecoarmor": 
            case "eco_armor": 
            case "armor": {
                reward.setType(TradeReward.Type.ECOARMOR);
                String[] tokens = EditorInput.armorTokens(rest);
                reward.setId(tokens[0]);
                reward.setArmorSlot(tokens[1]);
                reward.setAmount(EditorInput.parseInt(tokens[2]));
                break;
            }
            case "cratekey": 
            case "crate_key": 
            case "key": 
            case "crate": {
                reward.setType(TradeReward.Type.CRATE_KEY);
                String[] tokens = EditorInput.idAndAmount(rest);
                reward.setId(tokens[0]);
                reward.setAmount(EditorInput.parseInt(tokens[1]));
                break;
            }
            default: {
                throw new IllegalArgumentException("Unknown reward type: " + type);
            }
        }
        return reward;
    }

    private static void applyArmor(TradeCost cost, String rest) {
        String[] tokens = EditorInput.armorTokens(rest);
        cost.setId(tokens[0]);
        cost.setArmorSlot(tokens[1]);
        cost.setAmount(EditorInput.parseInt(tokens[2]));
    }

    private static String[] armorTokens(String rest) {
        String[] tokens = rest.trim().split("\\s+");
        if (tokens.length == 0 || tokens[0].isBlank()) {
            throw new IllegalArgumentException("Missing eco armour set id.");
        }
        String id = tokens[0];
        String slot = "HELMET";
        String amount = "1";
        if (id.contains(":")) {
            String[] split = id.split(":", 2);
            id = split[0];
            slot = split[1];
            if (tokens.length > 1) {
                amount = tokens[1];
            }
        } else if (tokens.length > 1 && EditorInput.isSlot(tokens[1])) {
            slot = tokens[1];
            if (tokens.length > 2) {
                amount = tokens[2];
            }
        } else if (tokens.length > 1) {
            amount = tokens[1];
        }
        return new String[]{id, slot.toUpperCase(Locale.ROOT), amount};
    }

    private static boolean isSlot(String value) {
        return switch (value.toLowerCase(Locale.ROOT)) {
            case "helmet", "head", "chestplate", "chest", "leggings", "legs", "boots", "feet" -> true;
            default -> false;
        };
    }

    private static String[] idAndAmount(String rest) {
        String[] tokens = rest.trim().split("\\s+");
        if (tokens.length == 0 || tokens[0].isBlank()) {
            throw new IllegalArgumentException("Missing id.");
        }
        return new String[]{tokens[0], tokens.length > 1 ? tokens[1] : "1"};
    }

    private static String[] splitType(String input) {
        if (input == null) {
            throw new IllegalArgumentException("Missing value.");
        }
        String trimmed = input.trim();
        int index = trimmed.indexOf(58);
        if (index <= 0) {
            throw new IllegalArgumentException("Missing type prefix (e.g. money:10000).");
        }
        return new String[]{trimmed.substring(0, index).trim().toLowerCase(Locale.ROOT), trimmed.substring(index + 1).trim()};
    }

    public static double parseMoney(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Missing amount.");
        }
        String cleaned = raw.trim().toLowerCase(Locale.ROOT).replace(",", "").replace("_", "").replace(" ", "");
        double multiplier = 1.0;
        String number = cleaned;
        if (cleaned.endsWith("k")) {
            multiplier = 1000.0;
            number = cleaned.substring(0, cleaned.length() - 1);
        } else if (cleaned.endsWith("m")) {
            multiplier = 1000000.0;
            number = cleaned.substring(0, cleaned.length() - 1);
        } else if (cleaned.endsWith("b")) {
            multiplier = 1.0E9;
            number = cleaned.substring(0, cleaned.length() - 1);
        }
        return Double.parseDouble(number) * multiplier;
    }

    public static int parseInt(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Missing amount.");
        }
        return (int)Math.round(EditorInput.parseMoney(raw));
    }
}

