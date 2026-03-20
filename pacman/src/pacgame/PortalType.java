package src.pacgame;

public enum PortalType {
    YELLOW,
    DARKGRAY,
    DARKGOLD,
    WHITE;

    public String getImageName() {
        switch (this) {
            case YELLOW: return "j_portalYellowTile.png";
            case DARKGRAY: return "l_portalDarkGrayTile.png";
            case DARKGOLD: return "k_portalDarkGoldTile.png";
            case WHITE: return "i_portalWhiteTile.png";
            default: {
                assert false;
            }
        }
        return null;
    }
}