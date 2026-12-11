package biz.princeps.lib.storage;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.function.Consumer;
import java.util.logging.Level;

/**
 * Project: LandLord
 * Created by Alex D. (SpatiumPrinceps)
 * Date: 26/4/18
 */
public class Datastorage {

    protected final Plugin plugin;
    protected final HikariDataSource ds;

    public Datastorage(Plugin plugin, String hostname, String port, String username, String password, String database) {
        this.plugin = plugin;

        HikariConfig hikariConfig = new HikariConfig();

        hikariConfig.setMaximumPoolSize(10);
        hikariConfig.setJdbcUrl("jdbc:mysql://" + hostname + ":" + port + "/" + database);
        hikariConfig.setUsername(username);
        hikariConfig.setPassword(password);
        hikariConfig.setMaxLifetime(600000L);
        hikariConfig.setIdleTimeout(300000L);
        hikariConfig.setLeakDetectionThreshold(300000L);
        hikariConfig.setConnectionTimeout(10000L);

        ds = new HikariDataSource(hikariConfig);
        setupDatabase();
    }

    public void close() {
        ds.close();
    }

    protected Connection getConnection() {
        try {
            return ds.getConnection();
        } catch (SQLException e) {
            plugin.getLogger().warning("Error while trying to pull a new connection: " + e.getMessage());
            return null;
        }
    }

    protected void setupDatabase() {

    }

    public void executeQueryAsync(String query, Consumer<ResultSet> consumer) {
        new BukkitRunnable() {
            @Override
            public void run() {
                executeQuery(query, consumer, new Object[0]);
            }
        }.runTaskAsynchronously(plugin);
    }

    public void executeUpdateAsync(String query, Object... args) {
        new BukkitRunnable() {
            @Override
            public void run() {
                executeUpdate(query, args);
            }
        }.runTaskAsynchronously(plugin);
    }

    public void executeAsync(String query, Object... args) {
        new BukkitRunnable() {
            @Override
            public void run() {
                execute(query, args);
            }
        }.runTaskAsynchronously(plugin);
    }

    public void executeQueryAsync(String query, Consumer<ResultSet> consumer, Object... args) {
        new BukkitRunnable() {
            @Override
            public void run() {
                executeQuery(query, consumer, args);
            }
        }.runTaskAsynchronously(plugin);
    }

    public void executeUpdate(String query, Object... args) {
        try (Connection con = getConnection()) {
            if (con == null) return;
            try (PreparedStatement st = con.prepareStatement(query)) {
                evalutePrepStmt(st, args);
                st.executeUpdate();
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("Error while executing update for query: " + query + "\nError:" + e.getMessage());
        }
    }

    public void execute(String query, Object... args) {
        try (Connection con = getConnection()) {
            if (con == null) return;
            try (PreparedStatement st = con.prepareStatement(query)) {
                evalutePrepStmt(st, args);
                st.execute();
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("Error while executing query: " + query + "\nError:" + e.getMessage());
        }
    }

    public void executeQuery(String query, Consumer<ResultSet> consumer, Object... args) {
        try (Connection con = getConnection()) {
            if (con == null) return;
            try (PreparedStatement st = con.prepareStatement(query)) {
                evalutePrepStmt(st, args);
                try (ResultSet res = st.executeQuery()) {
                    consumer.accept(res);
                }
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("Error while getting result set for query: " + query + "\nError:" + e.getMessage());
        }
    }

    public Triplet executeQuery(String query, Object... args) {
        Connection con = getConnection();
        if (con == null) {
            return null;
        }
        PreparedStatement st = null;
        try {
            st = con.prepareStatement(query);
            evalutePrepStmt(st, args);
            ResultSet res = st.executeQuery();
            return new Triplet(con, st, res);
        } catch (SQLException e) {
            plugin.getLogger().warning("Error while getting result set for query: " + query + "\nError:" + e.getMessage());
            try {
                if (st != null) st.close();
            } catch (SQLException ignored) {
            }
            try {
                con.close();
            } catch (SQLException ignored) {
            }
            return null;
        }
    }


    private void evalutePrepStmt(PreparedStatement st, Object... args) throws SQLException {
        if (args == null) {
            return;
        }
        for (int i = 0; i < args.length; i++) {
            Object obj = args[i];
            if (obj instanceof String s)
                st.setString(i + 1, s);
            else if (obj instanceof Integer in)
                st.setInt(i + 1, in);
            else if (obj instanceof Double d)
                st.setDouble(i + 1, d);
            else if (obj instanceof Float f)
                st.setFloat(i + 1, f);
            else if (obj instanceof Boolean b)
                st.setBoolean(i + 1, b);
            else if (obj instanceof Long l)
                st.setLong(i + 1, l);
            else if (obj == null)
                st.setNull(i + 1, Types.VARCHAR);
            else
                st.setObject(i + 1, obj);
        }
    }

    public static class Triplet {
        final Connection con;
        final PreparedStatement pr;
        final ResultSet res;

        public Triplet(Connection con, PreparedStatement pr, ResultSet res) {
            this.con = con;
            this.pr = pr;
            this.res = res;
        }

        public ResultSet getResultSet() {
            return res;
        }

        public void close() {
            try {
                res.close();
            } catch (SQLException e) {
                Bukkit.getLogger().log(Level.SEVERE, "Failed to close database resources", e);
            }
            try {
                pr.close();
            } catch (SQLException e) {
                Bukkit.getLogger().log(Level.SEVERE, "Failed to close database resources", e);
            }
            try {
                con.close();
            } catch (SQLException e) {
                Bukkit.getLogger().log(Level.SEVERE, "Failed to close database resources", e);
            }
        }
    }

}