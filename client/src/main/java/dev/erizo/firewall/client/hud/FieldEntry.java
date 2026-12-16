package dev.erizo.firewall.client.hud;

import dev.erizo.firewall.defense.EnemyKind;
import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.defense.UpgradeKind;

/** Names, field notes and unlock hints shared by the shop and the collection. */
public enum FieldEntry {
    CRIOLLA("Papa criolla", IconIds.towerIcon(TowerKind.SPIKE_WALL), "Espinas de alto daño",
            "Cada espina causa 3 de daño a una plaga. Siembra cerca de una curva para que tenga tiempo de atacar dos veces.",
            "40 bits   /   Alcance de 2 casillas", ""),
    IBIA("Ibia", IconIds.towerIcon(TowerKind.HONEYPOT), "Frena con su polen",
            "Su flor suelta polen que reduce un 30 % la velocidad de las plagas. Combínala con la papa criolla para que golpee más veces.",
            "50 bits   /   Alcance de 2 casillas", ""),
    CUBIO("Cubio", IconIds.towerIcon(TowerKind.SCANNER_LENS), "Revela el camuflaje",
            "La lente descubre los gorgojos ocultos. El rayo azul causa 1 de daño. Ubícalo antes de las otras defensas para que puedan ver su objetivo.",
            "60 bits   /   Alcance de 3 casillas", "Haz tu primera siembra"),
    CHUGUA("Chugua", IconIds.towerIcon(TowerKind.TRAFFIC_VALVE), "Dispersa avispas",
            "Su onda violeta reduce a la mitad la velocidad de las plagas y causa 1 de daño a cada avispa que alcanza. Funciona muy bien junto al avispero.",
            "70 bits   /   Alcance de 2,5 casillas", "Supera una oleada"),
    WORM("Gusano", IconIds.enemyIcon(EnemyKind.WORMY), "Se multiplica",
            "Cada gusano de la oleada genera una copia si sigue en el camino después de 6 segundos. Intenta eliminarlo cerca de la entrada.",
            "6 de vida   /   Recompensa de 5 bits", "Encuentra un gusano en el camino"),
    BEETLE("Escarabajo", IconIds.enemyIcon(EnemyKind.TROJY), "Transporta gusanos",
            "Cuando pasa la mitad del recorrido, deja dos gusanos en el camino. Elige el objetivo más fuerte con la papa criolla para frenarlo a tiempo.",
            "10 de vida   /   Recompensa de 10 bits", "Encuentra un escarabajo"),
    WEEVIL("Gorgojo", IconIds.enemyIcon(EnemyKind.PHISHER), "Llega camuflado",
            "Al entrar pasa inadvertido. El cubio puede descubrirlo para que los demás tubérculos lo ataquen.",
            "8 de vida   /   Recompensa de 12 bits", "Encuentra un gorgojo"),
    WASP("Avispa", IconIds.enemyIcon(EnemyKind.BUZZ_CLOUD_MEMBER), "Vuela en grupo",
            "Las avispas salen una tras otra. Cada una tiene poca vida, pero avanzan rápido. Una onda de chugua puede eliminar varias de golpe.",
            "1 de vida   /   Recompensa de 1 bit", "Encuentra una avispa"),
    RANGE("Más alcance", IconIds.upgradeIcon(UpgradeKind.EXTENDED_RANGE), "Cubre más terreno",
            "Cada compra añade una casilla al alcance. Puedes aplicarla dos veces en el mismo tubérculo. La nueva zona se ve al seleccionarlo.",
            "30 bits por mejora", ""),
    SHOT("Disparo extra", IconIds.upgradeIcon(UpgradeKind.DOUBLE_SHOT), "Un impacto adicional",
            "La papa criolla y el cubio lanzan un disparo más por ataque. Puedes repetir esta mejora hasta llenar los dos espacios.",
            "50 bits por mejora", "Mejora el alcance"),
    NEST("Avispero", "icon.nest", "Entrada de las avispas",
            "El nido de papel marca el inicio del recorrido cuando llegan las avispas. Revisa los retratos de la próxima oleada y prepara una chugua.",
            "Señal de oleada", "Observa la llegada de las avispas"),
    CORE("Núcleo", IconIds.NODE_INTEGRITY, "Protege la cosecha",
            "Las plagas que llegan al núcleo le quitan vida. Los gusanos y las avispas restan 1. Los escarabajos y los gorgojos restan 2.",
            "La partida termina al llegar a cero", "");

    public final String name;
    public final String icon;
    public final String ability;
    public final String notes;
    public final String stats;
    public final String hint;

    FieldEntry(String name, String icon, String ability, String notes, String stats, String hint) {
        this.name = name;
        this.icon = icon;
        this.ability = ability;
        this.notes = notes;
        this.stats = stats;
        this.hint = hint;
    }

    public static FieldEntry of(TowerKind kind) {
        return switch (kind) {
            case SPIKE_WALL -> CRIOLLA;
            case HONEYPOT -> IBIA;
            case SCANNER_LENS -> CUBIO;
            case TRAFFIC_VALVE -> CHUGUA;
        };
    }

    public static FieldEntry of(EnemyKind kind) {
        return switch (kind) {
            case WORMY -> WORM;
            case TROJY -> BEETLE;
            case PHISHER -> WEEVIL;
            case BUZZ_CLOUD_MEMBER -> WASP;
        };
    }
}
