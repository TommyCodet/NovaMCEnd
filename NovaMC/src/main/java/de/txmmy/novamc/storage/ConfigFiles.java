package de.txmmy.novamc.storage;
import org.bukkit.configuration.file.YamlConfiguration; import org.bukkit.plugin.java.JavaPlugin; import java.io.File; import java.util.*;
public final class ConfigFiles { private final JavaPlugin plugin; private final Map<String,YamlConfiguration> files=new HashMap<>(); public ConfigFiles(JavaPlugin p){plugin=p;}
 public YamlConfiguration load(String path){ return files.computeIfAbsent(path,k->{File f=new File(plugin.getDataFolder(),k); if(!f.exists()){f.getParentFile().mkdirs(); plugin.saveResource(k,false);} return YamlConfiguration.loadConfiguration(f);});}
 public void save(String path){try{load(path).save(new File(plugin.getDataFolder(),path));}catch(Exception e){plugin.getLogger().severe("Kann "+path+" nicht speichern: "+e.getMessage());}}
}
