/*
 * Ultimate CaseOpening, a Minecraft plugin by Cubexa Studio
 * Copyright (C) 2025 Cubexa Studio <https://github.com/CubexaStudio>
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */
package net.cubexa.caseopening.storage.types;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import net.cubexa.caseapi.models.CaseReward;
import net.cubexa.caseapi.models.DurationUnit;
import net.cubexa.caseopening.cases.CaseBlock;
import net.cubexa.caseopening.cases.CaseImpl;
import net.cubexa.caseopening.cases.rewards.CaseRewardImpl;
import net.cubexa.caseopening.cases.rewards.types.*;
import net.cubexa.caseopening.configs.values.StorageConfigValues;
import net.cubexa.caseopening.debug.Debug;
import net.cubexa.caseopening.players.PlayerData;
import net.cubexa.caseopening.storage.Storage;
import net.cubexa.caseopening.utils.itemstack.Base64ItemStackConverter;
import net.cubexa.caseopening.utils.messages.TextFormatUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.inventory.ItemStack;

import java.sql.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

/**
 * Handles all database interactions for the CaseOpening plugin using PostgreSQL.
 * <p>
 * Provides methods for creating database tables and managing player data, cases,
 * case blocks, and statistics in a PostgreSQL database.
 * </p>
 */
public class PostgreSqlStorage implements Storage {

    private final HikariDataSource dataSource;

    /**
     * Initializes the PostgreSQL storage connection using HikariCP and creates the
     * necessary database tables if they do not already exist.
     * <p>
     * Connection parameters are retrieved from {@link StorageConfigValues}.
     */
    public PostgreSqlStorage() {
        HikariConfig config = new HikariConfig();

        Debug.info("(PostgreSQL) Loading the PostgreSQL storage method...");
        config.setJdbcUrl("jdbc:postgresql://" + StorageConfigValues.EXTERNAL_DATABASE_IP + ":" + StorageConfigValues.EXTERNAL_DATABASE_PORT + "/" + StorageConfigValues.EXTERNAL_DATABASE_DATABASE);
        config.setUsername(StorageConfigValues.EXTERNAL_DATABASE_USERNAME);
        config.setPassword(StorageConfigValues.EXTERNAL_DATABASE_PASSWORD);
        config.setDriverClassName("org.postgresql.Driver");
        config.setMaximumPoolSize(Math.max(StorageConfigValues.MAX_CONNECTIONS, 1));
        config.setPoolName("CaseOpening-DB-Pool");

        if (StorageConfigValues.ADVANCED_SETTINGS_ENABLED) {
            config.setMinimumIdle(StorageConfigValues.ADVANCED_SETTINGS_MIN_IDLE);
            config.setIdleTimeout(StorageConfigValues.ADVANCED_SETTINGS_IDLE_TIMEOUT);
            config.setMaxLifetime(StorageConfigValues.ADVANCED_SETTINGS_MAX_LIFETIME);
            config.setConnectionTimeout(StorageConfigValues.ADVANCED_SETTINGS_CONNECTION_TIMEOUT);
            config.setConnectionTestQuery(StorageConfigValues.ADVANCED_SETTINGS_CONNECTION_TEST_QUERY);
            config.setValidationTimeout(StorageConfigValues.ADVANCED_SETTINGS_VALIDATION_TIMEOUT);
            config.setLeakDetectionThreshold(StorageConfigValues.ADVANCED_SETTINGS_LEAK_DETECTION_THRESHOLD);
            config.addDataSourceProperty("cachePrepStmts", StorageConfigValues.ADVANCED_SETTINGS_CACHE_PREPARED_STATEMENTS);
            config.addDataSourceProperty("prepStmtCacheSize", StorageConfigValues.ADVANCED_SETTINGS_PREPARED_STATEMENTS_CACHE);
            config.addDataSourceProperty("prepStmtCacheSqlLimit", StorageConfigValues.ADVANCED_SETTINGS_PREPARED_STATEMENTS_CACHE_SQL_LIMIT);
        }

        dataSource = new HikariDataSource(config);

        createTables();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void createTables() {
        try (Connection con = dataSource.getConnection()) {
            try (Statement statement = con.createStatement()) {
                statement.execute("CREATE TABLE IF NOT EXISTS cases (case_id VARCHAR(16) PRIMARY KEY, display_name VARCHAR(128) NOT NULL, item_stack TEXT NOT NULL, price INTEGER NOT NULL, with_glowing BOOLEAN NOT NULL, permission VARCHAR(255));");
                statement.execute("CREATE TABLE IF NOT EXISTS case_rewards ("
                        + "reward_index INTEGER NOT NULL, "
                        + "case_id VARCHAR(16) NOT NULL, "
                        + "reward_type VARCHAR(10) NOT NULL, "
                        + "chance DOUBLE NOT NULL, "
                        + "item_stack TEXT NOT NULL, "
                        + "money_amount DOUBLE NOT NULL, "
                        + "gems_amount INTEGER NOT NULL, "
                        + "permission VARCHAR(255) NOT NULL, "
                        + "duration BIGINT NOT NULL, "
                        + "duration_unit VARCHAR(8) NOT NULL, "
                        + "command VARCHAR(255) NOT NULL, "
                        + "with_broadcast_message BOOLEAN NOT NULL, "
                        + "limited BOOLEAN NOT NULL, "
                        + "max_draws INTEGER NOT NULL, "
                        + "remaining_draws INTEGER NOT NULL, "
                        + "PRIMARY KEY (reward_index, case_id), "
                        + "FOREIGN KEY (case_id) REFERENCES cases(case_id) ON DELETE CASCADE);");
                statement.execute("CREATE TABLE IF NOT EXISTS player_gems (player_uuid VARCHAR(36) PRIMARY KEY, gems INTEGER NOT NULL);");
                statement.execute("CREATE TABLE IF NOT EXISTS player_cases (player_uuid VARCHAR(36) NOT NULL, case_id VARCHAR(16) NOT NULL, amount INTEGER NOT NULL, PRIMARY KEY (player_uuid, case_id));");
                statement.execute("CREATE TABLE IF NOT EXISTS player_case_statistics (player_uuid VARCHAR(36) PRIMARY KEY, total_opened INTEGER NOT NULL);");
                statement.execute("CREATE TABLE IF NOT EXISTS case_blocks (" +
                        "server_id TEXT NOT NULL, " +
                        "world TEXT NOT NULL, " +
                        "pos_x DOUBLE NOT NULL, " +
                        "pos_y DOUBLE NOT NULL, " +
                        "pos_z DOUBLE NOT NULL, " +
                        "case_id VARCHAR(16), " +
                        "mobile BOOLEAN NOT NULL, " +
                        "mobile_uuid VARCHAR(36), " +
                        "with_hologram BOOLEAN NOT NULL, " +
                        "hologram TEXT, " +
                        "with_particles BOOLEAN NOT NULL, " +
                        "particles VARCHAR(64), " +
                        "PRIMARY KEY (server_id, world, pos_x, pos_y, pos_z));");
                
                Debug.info("(PostgreSqlStorage) Created missing database tables");
            } catch (SQLException e) {
                throw new RuntimeException("(PostgreSqlStorage) (1) Statement error while loading the tables: ", e);
            }
        } catch (SQLException e) {
            throw new RuntimeException("(PostgreSqlStorage) Connection error while loading the tables: ", e);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CompletableFuture<Void> savePlayerData(PlayerData playerData) {
        return CompletableFuture.runAsync(() -> {
            try (Connection con = dataSource.getConnection()) {
                try (PreparedStatement statement = con.prepareStatement("INSERT INTO player_gems (player_uuid, gems) VALUES (?, ?) ON CONFLICT(player_uuid) DO UPDATE SET gems = excluded.gems")) {
                    statement.setString(1, playerData.getPlayerUuid().toString());
                    statement.setInt(2, playerData.getGems());
                    statement.executeUpdate();
                } catch (SQLException e) {
                    throw new RuntimeException("(PostgreSqlStorage) (1) Statement error while saving the PlayerData: " + playerData, e);
                }

                for (Map.Entry<String, Integer> entry : playerData.getCasesMap().entrySet()) {
                    try (PreparedStatement statement = con.prepareStatement("INSERT INTO player_cases (player_uuid, case_id, amount) VALUES (?, ?, ?) ON CONFLICT(player_uuid, case_id) DO UPDATE SET amount = excluded.amount")) {
                        statement.setString(1, playerData.getPlayerUuid().toString());
                        statement.setString(2, entry.getKey());
                        statement.setInt(3, entry.getValue());

                        statement.executeUpdate();
                    } catch (SQLException e) {
                        throw new RuntimeException("(PostgreSqlStorage) (2) Statement error while saving the PlayerData: " + playerData, e);
                    }
                }

                try (PreparedStatement statement = con.prepareStatement("INSERT INTO player_case_statistics (player_uuid, total_opened) VALUES (?, ?) ON CONFLICT(player_uuid) DO UPDATE SET total_opened = excluded.total_opened")) {
                    statement.setString(1, playerData.getPlayerUuid().toString());
                    statement.setInt(2, playerData.getCasesOpened());

                    statement.executeUpdate();
                } catch (SQLException e) {
                    throw new RuntimeException("(PostgreSqlStorage) (3) Statement error while saving the PlayerData: " + playerData, e);
                }
            } catch (SQLException e) {
                throw new RuntimeException("(PostgreSqlStorage) Connection error while saving PlayerData: " + playerData, e);
            }
        }).exceptionally(ex -> {
            Debug.error(TextFormatUtil.stackTraceToString(ex));
            throw new CompletionException(ex);
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CompletableFuture<PlayerData> loadPlayerData(UUID uuid) {
        return CompletableFuture.supplyAsync(() -> {
            try (Connection con = dataSource.getConnection()) {
                int gems = 0;
                try (PreparedStatement statement = con.prepareStatement("SELECT gems FROM player_gems WHERE player_uuid = ?")) {
                    statement.setString(1, uuid.toString());

                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (resultSet.next()) {
                            gems = resultSet.getInt("gems");
                        }
                    } catch (SQLException e) {
                        throw new RuntimeException("(PostgreSqlStorage) (1) ResultSet error while loading PlayerData with the uuid: " + uuid, e);
                    }
                } catch (SQLException e) {
                    throw new RuntimeException("(PostgreSqlStorage) (1) Statement error while loading PlayerData with the uuid: " + uuid, e);
                }

                Map<String, Integer> cases = new HashMap<>();
                try (PreparedStatement statement = con.prepareStatement("SELECT case_id, amount FROM player_cases WHERE player_uuid = ?")) {
                    statement.setString(1, uuid.toString());
                    try (ResultSet resultSet = statement.executeQuery()) {
                        while (resultSet.next()) {
                            cases.put(resultSet.getString("case_id"), resultSet.getInt("amount"));
                        }
                    } catch (SQLException e) {
                        throw new RuntimeException("(PostgreSqlStorage) (2) ResultSet error while loading PlayerData with the uuid: " + uuid, e);
                    }
                } catch (SQLException e) {
                    throw new RuntimeException("(PostgreSqlStorage) (2) Statement error while loading PlayerData with the uuid: " + uuid, e);
                }

                int totalOpened = 0;
                try (PreparedStatement statement = con.prepareStatement("SELECT total_opened FROM player_case_statistics WHERE player_uuid = ?")) {
                    statement.setString(1, uuid.toString());
                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (resultSet.next()) {
                            totalOpened = resultSet.getInt("total_opened");
                        }
                    } catch (SQLException e) {
                        throw new RuntimeException("(PostgreSqlStorage) (3) ResultSet error while loading PlayerData with the uuid: " + uuid, e);
                    }
                } catch (SQLException e) {
                    throw new RuntimeException("(PostgreSqlStorage) (3) Statement error while loading PlayerData with the uuid: " + uuid, e);
                }

                return new PlayerData(uuid, gems, totalOpened, cases);
            } catch (SQLException e) {
                throw new RuntimeException("(PostgreSqlStorage) Connection error while loading PlayerData with the uuid: " + uuid, e);
            }
        }).exceptionally(ex -> {
            Debug.error(TextFormatUtil.stackTraceToString(ex));
            throw new CompletionException(ex);
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CompletableFuture<Integer> loadTotalCasesOpened() {
        return CompletableFuture.supplyAsync(() -> {
            try (Connection con = dataSource.getConnection()) {
                try (PreparedStatement statement = con.prepareStatement("SELECT SUM(total_opened) AS total FROM player_case_statistics"); ResultSet resultSet = statement.executeQuery()) {
                    if (!resultSet.next()) {
                        return 0;
                    }
                    return resultSet.getInt("total");
                } catch (SQLException e) {
                    throw new RuntimeException("(PostgreSqlStorage) (1) Statement error while loading total opened cases statistic", e);
                }
            } catch (SQLException e) {
                throw new RuntimeException("(PostgreSqlStorage) Connection error while loading total opened cases statistic", e);
            }
        }).exceptionally(ex -> {
            Debug.error(TextFormatUtil.stackTraceToString(ex));
            throw new CompletionException(ex);
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CompletableFuture<Void> saveCase(CaseImpl crate) {
        return CompletableFuture.runAsync(() -> {
            try (Connection con = dataSource.getConnection()) {
                try (PreparedStatement statement = con.prepareStatement("INSERT INTO cases (case_id, display_name, item_stack, price, with_glowing, permission) VALUES (?, ?, ?, ?, ?, ?) ON CONFLICT(case_id) DO UPDATE SET display_name = excluded.display_name, item_stack = excluded.item_stack, price = excluded.price, with_glowing = excluded.with_glowing, permission = excluded.permission")) {
                    statement.setString(1, crate.getCaseId());
                    statement.setString(2, crate.getDisplayName());
                    statement.setString(3, crate.getItemStackBase64());
                    statement.setInt(4, crate.getPrice());
                    statement.setBoolean(5, crate.isWithGlowing());
                    statement.setString(6, crate.getPermission());
                    statement.executeUpdate();
                } catch (SQLException e) {
                    throw new RuntimeException("(PostgreSqlStorage) (1) Statement error while saving case with ID: " + crate.getCaseId(), e);
                }

                try (PreparedStatement deleteStatement = con.prepareStatement("DELETE FROM case_rewards WHERE case_id = ?")) {
                    deleteStatement.setString(1, crate.getCaseId());
                    deleteStatement.executeUpdate();
                } catch (SQLException e) {
                    throw new RuntimeException("(PostgreSqlStorage) (2) Statement error while saving case with ID: " + crate.getCaseId(), e);
                }

                for (CaseReward reward : crate.getRewards()) {
                    try (PreparedStatement statement = con.prepareStatement("INSERT INTO case_rewards (reward_index, case_id, reward_type, chance, item_stack, money_amount, gems_amount, permission, duration, duration_unit, command, with_broadcast_message, limited, max_draws, remaining_draws) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
                        statement.setInt(1, reward.getIndex());
                        statement.setString(2, crate.getCaseId());
                        statement.setString(3, reward.getType().toString());
                        statement.setDouble(4, reward.getChance());
                        statement.setString(5, reward.getItemStackBase64());
                        statement.setBoolean(12, reward.isWithBroadcastMessage());
                        statement.setBoolean(13, reward.isLimited());
                        statement.setInt(14, reward.getMaxDraws());
                        statement.setInt(15, reward.getRemainingDraws());

                        switch (reward.getType()) {
                            case MONEY -> {
                                statement.setDouble(6, reward.getMoneyAmount());
                                statement.setInt(7, 0);
                                statement.setString(8, "0");
                                statement.setLong(9, 0);
                                statement.setString(10, "0");
                                statement.setString(11, "0");
                            }
                            case GEMS -> {
                                statement.setDouble(6, 0);
                                statement.setInt(7, reward.getGemsAmount());
                                statement.setString(8, "0");
                                statement.setLong(9, 0);
                                statement.setString(10, "0");
                                statement.setString(11, "0");
                            }
                            case PERMISSION -> {
                                PermissionCaseReward permissionReward = (PermissionCaseReward) reward;
                                statement.setDouble(6, 0);
                                statement.setInt(7, 0);
                                statement.setString(8, permissionReward.getPermission());
                                statement.setLong(9, permissionReward.getRawPermissionDuration());
                                statement.setString(10, permissionReward.getPermissionDurationUnit().name());
                                statement.setString(11, "0");
                            }
                            case ITEM -> {
                                statement.setDouble(6, 0);
                                statement.setInt(7, 0);
                                statement.setString(8, "0");
                                statement.setLong(9, 0);
                                statement.setString(10, "0");
                                statement.setString(11, "0");
                            }
                            case COMMAND -> {
                                statement.setDouble(6, 0);
                                statement.setInt(7, 0);
                                statement.setString(8, "0");
                                statement.setLong(9, 0);
                                statement.setString(10, "0");
                                statement.setString(11, reward.getCommand());
                            }
                        }

                        statement.executeUpdate();
                    } catch (SQLException e) {
                        throw new RuntimeException("(PostgreSqlStorage) (3) Statement error while saving case with ID: " + crate.getCaseId(), e);
                    }
                }
            } catch (SQLException e) {
                throw new RuntimeException("(PostgreSqlStorage) Connection error while saving case with ID: " + crate.getCaseId(), e);
            }
        }).exceptionally(ex -> {
            Debug.error(TextFormatUtil.stackTraceToString(ex));
            throw new CompletionException(ex);
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CompletableFuture<List<CaseImpl>> loadAllCases() {
        return CompletableFuture.supplyAsync(() -> {
            List<CaseImpl> crates = new ArrayList<>();
            try (Connection con = dataSource.getConnection()) {
                try (PreparedStatement statement = con.prepareStatement("SELECT case_id, display_name, item_stack, price, with_glowing, permission FROM cases ORDER BY case_id")) {
                    try (ResultSet resultSet = statement.executeQuery()) {
                        while (resultSet.next()) {
                            String caseId = resultSet.getString("case_id");
                            String displayName = resultSet.getString("display_name");
                            ItemStack itemStack = Base64ItemStackConverter.decode(resultSet.getString("item_stack"));
                            int price = resultSet.getInt("price");
                            boolean withGlowing = resultSet.getBoolean("with_glowing");
                            String permission = resultSet.getString("permission");
                            List<CaseRewardImpl> rewards = new ArrayList<>();
                            try (PreparedStatement rewardStatement = con.prepareStatement("SELECT * FROM case_rewards WHERE case_id = ? ORDER BY reward_index ASC")) {
                                rewardStatement.setString(1, caseId);
                                try (ResultSet rewardResultSet = rewardStatement.executeQuery()) {
                                    while (rewardResultSet.next()) {
                                        double chance = rewardResultSet.getDouble("chance");
                                        ItemStack rewardItemStack = Base64ItemStackConverter.decode(rewardResultSet.getString("item_stack"));
                                        boolean withBroadcastMessage = rewardResultSet.getBoolean("with_broadcast_message");
                                        boolean limited = rewardResultSet.getBoolean("limited");
                                        int maxDraws = rewardResultSet.getInt("max_draws");
                                        int remainingDraws = rewardResultSet.getInt("remaining_draws");
                                        CaseRewardImpl reward = switch (rewardResultSet.getString("reward_type").toLowerCase()) {
                                            case "money" -> new MoneyCaseReward(chance, rewardItemStack, withBroadcastMessage, limited, maxDraws, remainingDraws, rewardResultSet.getDouble("money_amount"));
                                            case "gems" -> new GemsCaseReward(chance, rewardItemStack, withBroadcastMessage, limited, maxDraws, remainingDraws, rewardResultSet.getInt("gems_amount"));
                                            case "permission" -> new PermissionCaseReward(chance, rewardItemStack, withBroadcastMessage, limited, maxDraws, remainingDraws, rewardResultSet.getString("permission"), rewardResultSet.getLong("duration"), DurationUnit.valueOf(rewardResultSet.getString("duration_unit")));
                                            case "command" -> new CommandCaseReward(chance, rewardItemStack, withBroadcastMessage, limited, maxDraws, remainingDraws, rewardResultSet.getString("command"));
                                            default -> new ItemCaseReward(chance, rewardItemStack, withBroadcastMessage, limited, maxDraws, remainingDraws);
                                        };
                                        int rewardIndex = rewardResultSet.getInt("reward_index");
                                        reward.setIndex(rewardIndex);

                                        rewards.add(rewardIndex, reward);
                                    }
                                } catch (SQLException e) {
                                    throw new RuntimeException("(PostgreSqlStorage) (2) ResultSet error while loading case rewards for case ID '" + caseId + "': ", e);
                                }
                            } catch (SQLException e) {
                                throw new RuntimeException("(PostgreSqlStorage) (2) Statement error while loading case rewards for case ID '" + caseId + "': ", e);
                            }
                            crates.add(new CaseImpl(caseId, displayName, itemStack, price, withGlowing, permission, rewards));
                        }
                    } catch (SQLException e) {
                        throw new RuntimeException("(PostgreSqlStorage) (1) ResultSet error while loading all cases: ", e);
                    }
                } catch (SQLException e) {
                    throw new RuntimeException("(PostgreSqlStorage) (1) Statement error while loading all cases: ", e);
                }
            } catch (SQLException e) {
                throw new RuntimeException("(PostgreSqlStorage) Connection error while loading all cases: ", e);
            }
            return crates;
        }).exceptionally(ex -> {
            Debug.error(TextFormatUtil.stackTraceToString(ex));
            throw new CompletionException(ex);
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CompletableFuture<List<String>> loadAllCaseIds() {
        return CompletableFuture.supplyAsync(()-> {
            List<String> caseIds = new ArrayList<>();
            try (Connection con = dataSource.getConnection()) {
                try (PreparedStatement statement = con.prepareStatement("SELECT case_id FROM cases")) {
                    try (ResultSet resultSet = statement.executeQuery()) {
                        while (resultSet.next()) {
                            caseIds.add(resultSet.getString("case_id"));
                        }
                    } catch (SQLException e) {
                        throw new RuntimeException("(PostgreSqlStorage) (1) ResultSet error while loading all case ids: ", e);
                    }

                    return caseIds;
                } catch (SQLException e) {
                    throw new RuntimeException("(PostgreSqlStorage) (1) Statement error while loading all case ids: ", e);
                }
            } catch (SQLException e) {
                throw new RuntimeException("(PostgreSqlStorage) Connection error while loading all case ids: ", e);
            }
        }).exceptionally(ex -> {
            Debug.error(TextFormatUtil.stackTraceToString(ex));
            throw new CompletionException(ex);
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CompletableFuture<CaseImpl> loadCase(String caseId) {
        return CompletableFuture.supplyAsync(() -> {
            try (Connection con = dataSource.getConnection()) {
                String displayName;
                ItemStack itemStack;
                int price;
                boolean withGlowing;
                String permission;

                try (PreparedStatement statement = con.prepareStatement("SELECT display_name, item_stack, price, with_glowing, permission FROM cases WHERE case_id = ?")) {
                    statement.setString(1, caseId);
                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (resultSet.next()) {
                            displayName = resultSet.getString("display_name");
                            itemStack = Base64ItemStackConverter.decode(resultSet.getString("item_stack"));
                            price = resultSet.getInt("price");
                            withGlowing = resultSet.getBoolean("with_glowing");
                            permission = resultSet.getString("permission");
                        } else {
                            return null;
                        }
                    } catch (SQLException e) {
                        throw new RuntimeException("(PostgreSqlStorage) (1) ResultSet error Error loading case with ID: " + caseId, e);
                    }
                } catch (SQLException e) {
                    throw new RuntimeException("(PostgreSqlStorage) (1) Statement error while loading case with ID: " + caseId, e);
                }

                List<CaseRewardImpl> rewards = new ArrayList<>();
                try (PreparedStatement statement = con.prepareStatement("SELECT * FROM case_rewards WHERE case_id = ? ORDER BY reward_index ASC")) {
                    statement.setString(1, caseId);
                    try (ResultSet resultSet = statement.executeQuery()) {
                        while (resultSet.next()) {
                            double chance = resultSet.getDouble("chance");
                            ItemStack rewardItemStack = Base64ItemStackConverter.decode(resultSet.getString("item_stack"));
                            boolean withBroadcastMessage = resultSet.getBoolean("with_broadcast_message");
                            boolean limited = resultSet.getBoolean("limited");
                            int maxDraws = resultSet.getInt("max_draws");
                            int remainingDraws = resultSet.getInt("remaining_draws");
                            CaseRewardImpl reward = switch (resultSet.getString("reward_type").toLowerCase()) {
                                case "money" -> new MoneyCaseReward(chance, rewardItemStack, withBroadcastMessage, limited, maxDraws, remainingDraws, resultSet.getDouble("money_amount"));
                                case "gems" -> new GemsCaseReward(chance, rewardItemStack, withBroadcastMessage, limited, maxDraws, remainingDraws, resultSet.getInt("gems_amount"));
                                case "permission" -> new PermissionCaseReward(chance, rewardItemStack, withBroadcastMessage, limited, maxDraws, remainingDraws, resultSet.getString("permission"), resultSet.getLong("duration"), DurationUnit.valueOf(resultSet.getString("duration_unit")));
                                case "command" -> new CommandCaseReward(chance, rewardItemStack, withBroadcastMessage, limited, maxDraws, remainingDraws, resultSet.getString("command"));
                                default -> new ItemCaseReward(chance, rewardItemStack, withBroadcastMessage, limited, maxDraws, remainingDraws);
                            };
                            int rewardIndex = resultSet.getInt("reward_index");
                            reward.setIndex(rewardIndex);
                            rewards.add(rewardIndex, reward);
                        }
                    } catch (SQLException e) {
                        throw new RuntimeException("(PostgreSqlStorage) (2) ResultSet error while loading case with ID: " + caseId, e);
                    }
                } catch (SQLException e) {
                    throw new RuntimeException("(PostgreSqlStorage) (2) Statement error while loading case with ID: " + caseId, e);
                }

                return new CaseImpl(caseId, displayName, itemStack, price, withGlowing, permission, rewards);
            } catch (SQLException e) {
                throw new RuntimeException("(PostgreSqlStorage) Connection error while loading case with ID: " + caseId, e);
            }
        }).exceptionally(ex -> {
            Debug.error(TextFormatUtil.stackTraceToString(ex));
            throw new CompletionException(ex);
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CompletableFuture<CaseImpl> loadCaseByRawDisplayName(String rawDisplayName) {
        return CompletableFuture.supplyAsync(() -> {
            try (Connection con = dataSource.getConnection()) {
                try (PreparedStatement statement = con.prepareStatement("SELECT * FROM cases")) {
                    try (ResultSet resultSet = statement.executeQuery()) {
                        while (resultSet.next()) {
                            String caseId = resultSet.getString("case_id");
                            String displayName = resultSet.getString("display_name");
                            String strippedName = displayName.replaceAll("<[^>]+>", "");
                            if (!strippedName.equalsIgnoreCase(rawDisplayName)) continue;
                            ItemStack itemStack = Base64ItemStackConverter.decode(resultSet.getString("item_stack"));
                            int price = resultSet.getInt("price");
                            boolean withGlowing = resultSet.getBoolean("with_glowing");
                            String permission = resultSet.getString("permission");
                            List<CaseRewardImpl> rewards = new ArrayList<>();

                            try (PreparedStatement rewardStatement = con.prepareStatement("SELECT * FROM case_rewards WHERE case_id = ? ORDER BY reward_index ASC")) {
                                rewardStatement.setString(1, caseId);
                                try (ResultSet rewardSet = rewardStatement.executeQuery()) {
                                    while (rewardSet.next()) {
                                        double chance = rewardSet.getDouble("chance");
                                        ItemStack rewardItemStack = Base64ItemStackConverter.decode(rewardSet.getString("item_stack"));
                                        boolean withBroadcastMessage = rewardSet.getBoolean("with_broadcast_message");
                                        boolean limited = rewardSet.getBoolean("limited");
                                        int maxDraws = rewardSet.getInt("max_draws");
                                        int remainingDraws = rewardSet.getInt("remaining_draws");
                                        CaseRewardImpl reward = switch (rewardSet.getString("reward_type").toLowerCase()) {
                                            case "money" -> new MoneyCaseReward(chance, rewardItemStack, withBroadcastMessage, limited, maxDraws, remainingDraws, rewardSet.getDouble("money_amount"));
                                            case "gems" -> new GemsCaseReward(chance, rewardItemStack, withBroadcastMessage, limited, maxDraws, remainingDraws, rewardSet.getInt("gems_amount"));
                                            case "permission" -> new PermissionCaseReward(chance, rewardItemStack, withBroadcastMessage, limited, maxDraws, remainingDraws, rewardSet.getString("permission"), rewardSet.getLong("duration"), DurationUnit.valueOf(rewardSet.getString("duration_unit")));
                                            case "command" -> new CommandCaseReward(chance, rewardItemStack, withBroadcastMessage, limited, maxDraws, remainingDraws, rewardSet.getString("command"));
                                            default -> new ItemCaseReward(chance, rewardItemStack, withBroadcastMessage, limited, maxDraws, remainingDraws);
                                        };
                                        int rewardIndex = rewardSet.getInt("reward_index");
                                        reward.setIndex(rewardIndex);
                                        rewards.add(rewardIndex, reward);
                                    }
                                } catch (SQLException e) {
                                    throw new RuntimeException("(PostgreSqlStorage) (2) ResultSet error while loading case by raw display name: " + rawDisplayName, e);
                                }
                            } catch (SQLException e) {
                                throw new RuntimeException("(PostgreSqlStorage) (2) Statement error while loading case by raw display name: " + rawDisplayName, e);
                            }

                            return new CaseImpl(caseId, displayName, itemStack, price, withGlowing, permission, rewards);
                        }
                    } catch (SQLException e) {
                        throw new RuntimeException("(PostgreSqlStorage) (1) ResultSet error while loading case by raw display name: " + rawDisplayName, e);
                    }
                } catch (SQLException e) {
                    throw new RuntimeException("(PostgreSqlStorage) (1) Statement error while loading case by raw display name: " + rawDisplayName, e);
                }
                return null;
            } catch (SQLException e) {
                throw new RuntimeException("(PostgreSqlStorage) Connection error while loading case by raw display name: " + rawDisplayName, e);
            }
        }).exceptionally(ex -> {
            Debug.error(TextFormatUtil.stackTraceToString(ex));
            throw new CompletionException(ex);
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CompletableFuture<Void> deleteCase(String caseId) {
        return CompletableFuture.runAsync(() -> {
            try (Connection con = dataSource.getConnection()) {
                try (PreparedStatement statement = con.prepareStatement("DELETE FROM cases WHERE case_id = ?")) {
                    statement.setString(1, caseId);
                    statement.executeUpdate();
                } catch (SQLException e) {
                    throw new RuntimeException("(PostgreSqlStorage) (1) Statement error while deleting case with ID: " + caseId, e);
                }
            } catch (SQLException e) {
                throw new RuntimeException("(PostgreSqlStorage) Connection error while deleting case with ID: " + caseId, e);
            }
        }).exceptionally(ex -> {
            Debug.error(TextFormatUtil.stackTraceToString(ex));
            throw new CompletionException(ex);
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CompletableFuture<HashSet<CaseBlock>> loadAllCaseBlocks(String world) {
        return CompletableFuture.supplyAsync(()-> {
            try (Connection con = dataSource.getConnection()) {
                try (PreparedStatement statement = con.prepareStatement("SELECT * FROM case_blocks WHERE server_id = ? AND world = ?")) {
                    statement.setString(1, StorageConfigValues.SERVER_ID);
                    statement.setString(2, world);
                    try (ResultSet resultSet = statement.executeQuery()) {
                        HashSet<CaseBlock> caseBlocks = new HashSet<>();
                        while (resultSet.next()) {
                            String mobileCaseOwnerUuid = resultSet.getString("mobile_uuid");
                            String particles = resultSet.getString("particles");
                            caseBlocks.add(new CaseBlock(new Location(Bukkit.getWorld(world), resultSet.getDouble("pos_x"), resultSet.getDouble("pos_y"), resultSet.getDouble("pos_z")),
                                    resultSet.getString("case_id"),
                                    resultSet.getBoolean("mobile"),
                                    mobileCaseOwnerUuid != null ? UUID.fromString(mobileCaseOwnerUuid) : null,
                                    resultSet.getBoolean("with_hologram"),
                                    Arrays.asList(resultSet.getString("hologram").split("\n")),
                                    resultSet.getBoolean("with_particles"),
                                    particles != null ? Particle.valueOf(particles) : null));
                        }

                        return caseBlocks;
                    } catch (SQLException e) {
                        throw new RuntimeException("(PostgreSqlStorage) (1) ResultSet error while loading all case blocks in the world: " + world, e);
                    }
                } catch (SQLException e) {
                    throw new RuntimeException("(PostgreSqlStorage) (1) Statement error while loading all case blocks in the world: " + world, e);
                }
            } catch (SQLException e) {
                throw new RuntimeException("(PostgreSqlStorage) Connection error while loading all case blocks in the world: " + world, e);
            }
        }).exceptionally(ex -> {
            Debug.error(TextFormatUtil.stackTraceToString(ex));
            throw new CompletionException(ex);
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CompletableFuture<Void> saveCaseBlock(CaseBlock caseBlock) {
        return CompletableFuture.runAsync(()-> {
            try (Connection con = dataSource.getConnection()) {
                try (PreparedStatement statement = con.prepareStatement("INSERT INTO case_blocks (server_id, world, pos_x, pos_y, pos_z, case_id, mobile, mobile_uuid, with_hologram, hologram, with_particles, particles) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) ON CONFLICT(server_id, world, pos_x, pos_y, pos_z) DO UPDATE SET case_id = excluded.case_id, mobile = excluded.mobile, mobile_uuid = excluded.mobile_uuid, with_hologram = excluded.with_hologram, hologram = excluded.hologram, with_particles = excluded.with_particles, particles = excluded.particles")) {
                    Location loc = caseBlock.getBlock().getLocation();

                    World world = loc.getWorld();
                    if (world == null) {
                        throw new RuntimeException("(PostgreSqlStorage) (1) Statement error while saving a case block: world is null");
                    }

                    statement.setString(1, StorageConfigValues.SERVER_ID);
                    statement.setString(2, world.getName());
                    statement.setDouble(3, loc.getX());
                    statement.setDouble(4, loc.getY());
                    statement.setDouble(5, loc.getZ());
                    statement.setString(6, caseBlock.getCaseId());
                    statement.setBoolean(7, !caseBlock.isSolidCaseBlock());
                    statement.setString(8, caseBlock.getBlockOwnerUuid() != null ? caseBlock.getBlockOwnerUuid().toString() : null);
                    statement.setBoolean(9, caseBlock.isWithHologram());
                    statement.setString(10, String.join("\n", caseBlock.getHologramContent()));
                    statement.setBoolean(11, caseBlock.isWithParticles());
                    statement.setString(12, caseBlock.getParticles() != null ? caseBlock.getParticles().name() : null);
                    statement.executeUpdate();
                } catch (SQLException e) {
                    throw new RuntimeException("(PostgreSqlStorage) (1) Statement error while saving a case block: ", e);
                }
            } catch (SQLException e) {
                throw new RuntimeException("(PostgreSqlStorage) Connection error while saving a case block: ", e);
            }
        }).exceptionally(ex -> {
            Debug.error(TextFormatUtil.stackTraceToString(ex));
            throw new CompletionException(ex);
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CompletableFuture<Void> deleteCaseBlock(CaseBlock caseBlock) {
        return CompletableFuture.runAsync(() -> {
            try (Connection con = dataSource.getConnection()) {
                try (PreparedStatement statement = con.prepareStatement("DELETE FROM case_blocks WHERE server_id = ? AND world = ? AND pos_x = ? AND pos_y = ? AND pos_z = ?")) {
                    Location loc = caseBlock.getBlock().getLocation();

                    World world = loc.getWorld();
                    if (world == null) {
                        throw new RuntimeException("(PostgreSqlStorage) (1) Statement error while deleting a case block: world is null");
                    }

                    statement.setString(1, StorageConfigValues.SERVER_ID);
                    statement.setString(2, world.getName());
                    statement.setDouble(3, loc.getX());
                    statement.setDouble(4, loc.getY());
                    statement.setDouble(5, loc.getZ());
                    statement.executeUpdate();
                } catch (SQLException e) {
                    throw new RuntimeException("(PostgreSqlStorage) (1) Statement error while deleting a case block: ", e);
                }
            } catch (SQLException e) {
                throw new RuntimeException("(PostgreSqlStorage) Connection error while deleting a case block: ", e);
            }
        }).exceptionally(ex -> {
            Debug.error(TextFormatUtil.stackTraceToString(ex));
            throw new CompletionException(ex);
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void closeConnections() {
        dataSource.close();
    }
}