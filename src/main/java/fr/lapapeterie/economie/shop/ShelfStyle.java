package fr.lapapeterie.economie.shop;

/** Modèles d'étagère : nombre de niveaux et hauteur (en pixels) du dessus de chaque planche. */
public enum ShelfStyle {
    /** Étagère en bois, 2 niveaux. */
    ETAGERE(1, 8.5F),
    /** Gondole de supermarché blanche, 3 niveaux. */
    GONDOLE(1, 6, 11),
    /** Rayonnage mural à montants, 3 niveaux. */
    MURALE(1, 6, 11),
    /** Portant à vêtements : chaussures en bas, vêtements suspendus à la barre. */
    DRESSING(2, 8);

    private final float[] bases;

    ShelfStyle(float... bases) {
        this.bases = bases;
    }

    public int levels() {
        return bases.length;
    }

    public int slots() {
        return bases.length * 3;
    }

    /** Hauteur (en blocs) de la planche du niveau. */
    public float base(int level) {
        return bases[level] / 16F;
    }

    /** Niveau supérieur suspendu (portant). */
    public boolean hanging(int level) {
        return this == DRESSING && level == 1;
    }

    /** Niveau correspondant à une hauteur dans le bloc. */
    public int levelAt(double y) {
        int level = 0;
        for (int i = 1; i < bases.length; i++) {
            if (y >= base(i) - 0.04) {
                level = i;
            }
        }
        return level;
    }
}
