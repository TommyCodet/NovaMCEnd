# NovaMC 6.1.0
Paper-Plugin für Java 21 mit Vault-Economy, SQLite, PlaceholderAPI, Sell-/Shop-GUIs, Astra, AFK, Astra-Ausrüstung, 3x3-AstraPickaxe, echten Spawnern und Crates.

## Build
```bash
mvn clean package
```
Ergebnis: `target/NovaMC-6.1.0.jar`

## Laufzeit-Abhängigkeiten
- Vault (Pflicht)
- ein Server kann NovaMC selbst als Economy-Provider verwenden
- PlaceholderAPI optional

## Noch serverseitig zu testen
- Schutzplugin-Interaktion des 3x3-Abbaus
- gleichzeitige Crate-Nutzung unter hoher Last
- alle Armor-Trim-/Enchantment-Darstellungen auf der konkreten Paper-Unterversion
- WorldEdit-Auswahl (optional spezifiziert, nicht implementiert; pos1/pos2 funktionieren)
- Multiverse-Core ist softdepend, aber für diese Funktionsmenge nicht aktiv verwendet
