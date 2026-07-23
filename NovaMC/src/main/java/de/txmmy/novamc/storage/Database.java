package de.txmmy.novamc.storage;
import org.bukkit.plugin.java.JavaPlugin; import java.io.File; import java.sql.*; import java.util.*; import java.util.concurrent.ConcurrentHashMap;
public final class Database implements AutoCloseable {
 private final JavaPlugin plugin; private Connection connection; private final Map<UUID,Account> cache=new ConcurrentHashMap<>(); private final double start;
 public record Account(double coins,long astra){}
 public Database(JavaPlugin p){plugin=p; start=p.getConfig().getDouble("economy.starting-balance",1000);}
 public synchronized void open() throws SQLException { File dir=new File(plugin.getDataFolder(),"data");dir.mkdirs(); connection=DriverManager.getConnection("jdbc:sqlite:"+new File(dir,"novamc.db").getAbsolutePath()); try(Statement s=connection.createStatement()){s.execute("PRAGMA journal_mode=WAL");s.execute("CREATE TABLE IF NOT EXISTS player_balances(uuid TEXT PRIMARY KEY, coins REAL NOT NULL, astra INTEGER NOT NULL)");}}
 public Account account(UUID id){Account a=cache.get(id); if(a!=null)return a; synchronized(this){try(PreparedStatement ps=connection.prepareStatement("SELECT coins,astra FROM player_balances WHERE uuid=?")){ps.setString(1,id.toString());try(ResultSet r=ps.executeQuery()){if(r.next())a=new Account(r.getDouble(1),r.getLong(2));}}catch(SQLException e){plugin.getLogger().severe(e.getMessage());} if(a==null){a=new Account(start,0);save(id,a);} cache.put(id,a);return a;}}
 public synchronized void setCoins(UUID id,double v){Account a=new Account(Math.max(0,v),account(id).astra());cache.put(id,a);save(id,a);} public synchronized void setAstra(UUID id,long v){Account a=new Account(account(id).coins(),Math.max(0,v));cache.put(id,a);save(id,a);}
 private void save(UUID id,Account a){try(PreparedStatement ps=connection.prepareStatement("INSERT INTO player_balances(uuid,coins,astra) VALUES(?,?,?) ON CONFLICT(uuid) DO UPDATE SET coins=excluded.coins,astra=excluded.astra")){ps.setString(1,id.toString());ps.setDouble(2,a.coins());ps.setLong(3,a.astra());ps.executeUpdate();}catch(SQLException e){plugin.getLogger().severe(e.getMessage());}}
 public synchronized void flush(){cache.forEach(this::save);} public synchronized void close(){flush();try{if(connection!=null)connection.close();}catch(SQLException ignored){}}
}
