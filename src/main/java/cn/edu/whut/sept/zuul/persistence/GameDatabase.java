package cn.edu.whut.sept.zuul.persistence;

import cn.edu.whut.sept.zuul.GameSave;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;

/**
 * 本地玩家数据库。
 *
 * <p>负责创建玩家档案和读写界面设置。数据库使用 SQLite，
 * 默认文件位于用户目录下的 {@code .world-of-zuul/world-of-zuul.db}。</p>
 *
 * @author 刘嘉慧
 * @version 1.0
 */
public final class GameDatabase implements AutoCloseable
{
    /** 默认数据库文件名。 */
    private static final String DEFAULT_FILE = "world-of-zuul.db";

    /** 默认数据目录名。 */
    private static final String DEFAULT_DIRECTORY = ".world-of-zuul";

    /** 数据库连接。 */
    private final Connection connection;

    /**
     * 打开指定路径的数据库。
     *
     * @param databasePath 数据库文件路径
     * @throws SQLException 打开或初始化数据库失败时
     */
    public GameDatabase(String databasePath) throws SQLException
    {
        if (databasePath == null || databasePath.isBlank()) {
            throw new IllegalArgumentException("数据库路径不能为空");
        }

        Path path = Path.of(databasePath).toAbsolutePath();

        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
        }
        catch (IOException e) {
            throw new SQLException("无法创建数据库目录: " + path, e);
        }

        try {
            Class.forName("org.sqlite.JDBC");
        }
        catch (ClassNotFoundException e) {
            throw new SQLException("未找到 SQLite JDBC 驱动", e);
        }

        connection = DriverManager.getConnection("jdbc:sqlite:" + path);
        initializeSchema();
    }

    /**
     * 打开用户目录下的默认数据库。
     *
     * @return 数据库连接
     * @throws SQLException 打开数据库失败时
     */
    public static GameDatabase defaultDatabase() throws SQLException
    {
        Path directory = Path.of(System.getProperty("user.home"),
                DEFAULT_DIRECTORY);
        return new GameDatabase(directory.resolve(DEFAULT_FILE).toString());
    }

    private void initializeSchema() throws SQLException
    {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS players ("
                    + "username TEXT PRIMARY KEY, "
                    + "created_at TEXT NOT NULL)");

            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS saves ("
                    + "username TEXT PRIMARY KEY, "
                    + "data BLOB NOT NULL, "
                    + "updated_at TEXT NOT NULL)");

            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS settings ("
                    + "username TEXT NOT NULL, "
                    + "setting_key TEXT NOT NULL, "
                    + "setting_value TEXT NOT NULL, "
                    + "PRIMARY KEY (username, setting_key))");
        }
    }

    /**
     * 登录或创建玩家。
     *
     * @param username 用户名
     * @throws SQLException 写入失败时
     */
    public void loginOrCreate(String username) throws SQLException
    {
        validateUsername(username);

        String sql = "INSERT OR IGNORE INTO players(username, created_at) "
                + "VALUES (?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, Instant.now().toString());
            statement.executeUpdate();
        }
    }

    /**
     * 判断玩家是否存在。
     *
     * @param username 用户名
     * @return 存在时返回 {@code true}
     * @throws SQLException 查询失败时
     */
    public boolean playerExists(String username) throws SQLException
    {
        validateUsername(username);

        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT 1 FROM players WHERE username = ?")) {
            statement.setString(1, username);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    /**
     * 保存界面设置。
     *
     * @param username 用户名
     * @param key 设置名
     * @param value 设置值
     * @throws SQLException 写入失败时
     */
    public void saveSetting(String username, String key, String value)
            throws SQLException
    {
        validateUsername(username);
        validateSettingKey(key);

        String sql = "INSERT INTO settings(username, setting_key, setting_value) "
                + "VALUES (?, ?, ?) "
                + "ON CONFLICT(username, setting_key) "
                + "DO UPDATE SET setting_value = excluded.setting_value";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, key);
            statement.setString(3, value == null ? "" : value);
            statement.executeUpdate();
        }
    }

    /**
     * 读取界面设置。
     *
     * @param username 用户名
     * @param key 设置名
     * @return 设置值；不存在时返回 {@code null}
     * @throws SQLException 查询失败时
     */
    public String loadSetting(String username, String key) throws SQLException
    {
        validateUsername(username);
        validateSettingKey(key);

        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT setting_value FROM settings "
                + "WHERE username = ? AND setting_key = ?")) {
            statement.setString(1, username);
            statement.setString(2, key);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getString(1) : null;
            }
        }
    }

    private void validateUsername(String username)
    {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("用户名不能为空");
        }
    }

    private void validateSettingKey(String key)
    {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("设置名不能为空");
        }
    }

    /**
     * 保存游戏状态。
     *
     * @param username 用户名
     * @param save 游戏存档
     * @throws SQLException 写入失败时
     */
    public void saveGame(String username, GameSave save)
            throws SQLException
    {
        validateUsername(username);

        if (save == null) {
            throw new IllegalArgumentException("存档不能为空");
        }

        byte[] data;

        try (ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                ObjectOutputStream output = new ObjectOutputStream(bytes)) {
            output.writeObject(save);
            data = bytes.toByteArray();
        }
        catch (IOException e) {
            throw new SQLException("序列化游戏存档失败", e);
        }

        String sql = "INSERT INTO saves(username, data, updated_at) "
                + "VALUES (?, ?, ?) "
                + "ON CONFLICT(username) DO UPDATE SET "
                + "data = excluded.data, updated_at = excluded.updated_at";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setBytes(2, data);
            statement.setString(3, Instant.now().toString());
            statement.executeUpdate();
        }
    }

    /**
     * 读取游戏状态。
     *
     * @param username 用户名
     * @return 游戏存档；不存在时返回 {@code null}
     * @throws SQLException 读取或反序列化失败时
     */
    public GameSave loadGame(String username) throws SQLException
    {
        validateUsername(username);

        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT data FROM saves WHERE username = ?")) {
            statement.setString(1, username);

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }

                byte[] data = result.getBytes(1);

                try (ByteArrayInputStream bytes =
                        new ByteArrayInputStream(data);
                        ObjectInputStream input =
                                new ObjectInputStream(bytes)) {
                    return (GameSave) input.readObject();
                }
                catch (IOException | ClassNotFoundException e) {
                    throw new SQLException("反序列化游戏存档失败", e);
                }
            }
        }
    }

    @Override
    public void close() throws SQLException
    {
        connection.close();
    }
}
