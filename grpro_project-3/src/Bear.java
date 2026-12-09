import itumulator.world.World;
import itumulator.world.Location;

/**
 * Repræsenterer en bjørn i simulationen.
 *
 * Bjørnen kan jage andre dyr, spise ådsler, buske og græs.
 * Den har et territorium, som den normalt bevæger sig inden for.
 * Hvis bjørnen ikke finder mad gennem flere ture, begynder den
 * at bevæge sig frit og dør til sidst af sult.
 */

public class Bear extends Animal { 

/**
 * Den maksimale afstand fra territoriets centrum,
 * som bjørnen må bevæge sig inden for.
 */
private static final int TERRITORY_RADIUS = 5;  // Bjørnens territorium har en radius på 5 felter. 

/**
 * Positionen for centrum af bjørnens territorium.
 */
private Location territoryCenter = null; // Midten af bjørnens territorium. 

/**
 * Antallet af dagture, hvor bjørnen ikke har fundet mad.
 */
private int turnsWithoutHunting = 0;

    /**
     * Gemmer bjørnens startposition som centrum for dens territorium.
     * Positionen gemmes kun første gang metoden kaldes.
     *
     * @param world Den verden, som bjørnen befinder sig i.
     */
    private void setTerritoryCenter(World world) { // Gemmer bjørnens startposition.
        if (territoryCenter == null) {
            territoryCenter = world.getLocation(this);
        }
    }

    /**
     * Angiver den mængde kød, som bjørnen efterlader,
     * når den dør.
     *
     * @return Bjørnens kødmængde, som er 6.
     */
    @Override
    protected int getMeatAmount() {
        return 6;
    }

    /**
     * Udfører bjørnens handlinger i simulationen.
     *
     * Bjørnen forsøger først at spise et nærliggende ådsel,
     * jage et dyr, spise fra en busk eller spise græs.
     * Hvis den ikke finder mad, øges dens sulttæller i dagtimerne.
     * Efter tre ture uden mad bevæger den sig frit for at lede
     * efter føde. Efter ti dagture uden mad dør den.
     *
     * @param world Den verden, som bjørnen befinder sig i.
     */
    @Override
    public void act(World world) { 
        setTerritoryCenter(world); // Sørger for at gemme startpositionen.

        if (eatNearbyCarcass(world) || hunt(world) || eatBush(world) || eatGrass(world)) {
            turnsWithoutHunting = 0; // Bjørnen har spist, så tælleren starter forfra
            return;
        }

        if (world.isDay()) {
            turnsWithoutHunting++;

            if (turnsWithoutHunting >= 10) {
                die(world);
                return;
            }
        }

        if (turnsWithoutHunting >= 3) { // Hvis bjørnen har været sulten i mindst 3 dagture, må den bevæge sig frit for at lede efter mad.
                    moveRandomly(world);
        } else {
                    moveWithinTerritory(world);
        }

        if (eatGrass(world)) {
            turnsWithoutHunting = 0;
        }

    } 

    /**
     * Flytter bjørnen til et tilfældigt ledigt nabofelt
     * inden for dens territorium.
     * Hvis der ikke findes et ledigt nabofelt inden for
     * territoriet, bliver bjørnen stående.
     *
     * @param world Den verden, som bjørnen befinder sig i.
     */
    private void moveWithinTerritory(World world) {  // Flytter bjørnen tilfældigt inden for dens territorium.
        Location currentLocation = world.getLocation(this); 

            for ( Location location : world.getEmptySurroundingTiles(currentLocation)) { 
                int xDistance = location.getX() - territoryCenter.getX();
                int yDistance = location.getY() - territoryCenter.getY();

                    if (xDistance < 0) {
                        xDistance = -xDistance;
                    }

                    if (yDistance < 0) {
                        yDistance = -yDistance;
                    } 
                   
                    if (xDistance <= TERRITORY_RADIUS && yDistance <= TERRITORY_RADIUS) {  // Kontrollerer, om feltet er inden for territoriets radius.
                        world.move(this, location);
                        return;
                    }
            } 
    } 
    
    /**
     * Forsøger at spise fra en busk på et af de omkringliggende felter.
     * Hvis bjørnen finder en busk, der kan spises fra, får den energi.
     * Almindelige buske fjernes efterfølgende, mens bærbuske bevares.
     *
     * @param world Den verden, som bjørnen befinder sig i.
     * @return true hvis bjørnen spiste fra en busk,
     *         ellers false.
     */
    private boolean eatBush(World world) {
        Location bearLocation = world.getLocation(this);

        for (Location neighbor : world.getSurroundingTiles(bearLocation)) {
            Object food = world.getTile(neighbor);

            if (food instanceof Bush bush && bush.eat()) {
                energy += bush.getEnergyValue(); // Giver bjørnen energi.

                if (!bush.isBerryBush()) {
                    world.delete(bush); // Almindelig busk forsvinder.
                }

            return true; // Bjørnen har spist fra én busk.
            }   
        }

        return false; 
    }
} 

