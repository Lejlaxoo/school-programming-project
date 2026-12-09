/**
 * Repræsenterer en bærbusk i simulationen.
 *
 * BerryBush nedarver fra Bush og oprettes som en busk,
 * der er markeret som en bærbusk.
 */
public class BerryBush extends Bush {

    /**
     * Opretter en ny bærbusk.
     * Kalder konstruktøren i Bush med true for at angive,
     * at busken er en bærbusk.
     */
    public BerryBush() {
        super(true);
    }
}