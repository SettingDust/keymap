package keymap

data class Release(val game: String, val forge: String, val baseApi: String, val keys: String, val lifecycle: String, val menu: String) {
    val legacy = game == "1.20.1"
    val java = when {
        legacy -> 17
        game.startsWith("1.") -> 21
        else -> 25
    }
    val patch = if (java == 21) game.removePrefix("1.21").removePrefix(".").toIntOrNull() ?: 0 else if (legacy) -1 else 12
    val suffix = game.removePrefix("1.")
    val id = "mc" + game.replace('.', '_')
}

val releases = listOf(
    Release("1.20.1", "47.4.29", "0.4.32+1802ada577", "1.0.38+1802ada577", "2.2.23+1802ada577", "7.2.2"),
    Release("1.21", "21.0.167", "0.4.42+6573ed8cd1", "1.0.47+0af3f5a7d1", "2.3.12+6c1df360d1", "11.0.5"),
    Release("1.21.1", "21.1.268", "0.4.42+6573ed8c19", "1.0.47+0af3f5a719", "2.6.0+0865547519", "11.0.5"),
    Release("1.21.2", "21.2.1-beta", "0.4.48+c47b9d4373", "1.0.53+c47b9d4373", "2.3.22+c47b9d4373", "12.0.0"),
    Release("1.21.3", "21.3.100", "0.4.50+119c825640", "1.0.53+fd37071f40", "2.5.1+6da5ef6940", "12.0.0"),
    Release("1.21.4", "21.4.161", "0.4.54+b47eab6b04", "1.0.57+7d48d43904", "2.5.4+bf2a60eb04", "13.0.3"),
    Release("1.21.5", "21.5.101", "0.4.62+73a52b4b49", "1.0.63+ecf51cdc49", "2.6.0+230071a049", "14.0.1"),
    Release("1.21.6", "21.6.20-beta", "0.4.64+9ec45cd896", "1.0.65+946bf4c396", "2.6.3+db4dfd8596", "15.0.0"),
    Release("1.21.7", "21.7.25-beta", "0.4.64+9ec45cd86c", "1.0.65+946bf4c36c", "2.6.3+db4dfd856c", "15.0.0"),
    Release("1.21.8", "21.8.57", "0.5.0+cd8c0daa2c", "1.0.65+946bf4c32c", "2.6.4+db4dfd852c", "15.0.0"),
    Release("1.21.9", "21.9.16-beta", "1.0.0+14b92d897d", "1.1.1+b3ba9c487d", "2.6.9+33df5e6e7d", "16.0.0"),
    Release("1.21.10", "21.10.64", "1.0.0+14b92d896f", "1.1.1+b3ba9c486f", "2.6.9+33df5e6e6f", "16.0.0"),
    Release("1.21.11", "21.11.48", "1.0.5+4ebb5c083e", "1.1.7+4fc5413f3e", "2.6.15+4ebb5c083e", "17.0.0"),
    Release("26.1", "26.1.0.19-beta", "2.0.3+ece0632347", "2.0.4+e2bdee7847", "4.0.6+a9b9c17647", "18.0.2"),
    Release("26.1.1", "26.1.1.15-beta", "2.0.3+ece06323b3", "2.0.4+e2bdee78b3", "4.0.6+a9b9c176b3", "18.0.2"),
    Release("26.1.2", "26.1.2.130", "2.0.3+ece063234c", "2.0.4+e2bdee784c", "4.1.1+df84eb3d4c", "18.0.2"),
    Release("26.2", "26.2.0.95", "2.0.5+ece063239e", "2.0.6+e2bdee789e", "4.1.5+29b6eb019e", "20.0.5"),
    Release("26.3", "26.3.0.119", "2.1.1+83db0abb5d", "2.1.2+eef706a05d", "4.1.12+12f409e25d", "21.0.3"),
    Release("26.4", "26.4.0.33-beta", "2.1.2+59cb0b3b72", "2.1.4+4382210272", "4.1.15+766e951b72", "22.0.0-rc.1"),
)
