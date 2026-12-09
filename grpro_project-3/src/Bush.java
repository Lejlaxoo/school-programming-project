import itumulator.executable.DisplayInformation;
import itumulator.simulator.Actor;
import itumulator.world.World; 
import java.awt.Color;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;

/**
 * Repræsenterer en busk i simulationen.
 *
 * En busk kan enten være en almindelig busk eller en bærbusk.
 * Dyr kan spise fra busken og få energi.
 * Bærbuske indeholder et begrænset antal bær, som løbende
 * bliver gendannet, mens almindelige buske kan spises én gang
 * og derefter fjernes fra simulationen.
 *
 * Klassen implementerer Actor for at kunne opdatere buskens
 * tilstand og DynamicDisplayInformationProvider for at
 * bestemme, hvordan busken vises i simulationen.
 */
public class Bush implements Actor, DynamicDisplayInformationProvider {

    /**
     * Angiver, om busken er en bærbusk eller en almindelig busk.
     */
    private boolean isBerryBush;

    /**
     * Antallet af bær, som busken aktuelt indeholder.
     * En bærbusk starter med tre bær.
     */
    private int berries = 3; 
     
    /**
     * Tæller antallet af ture, siden bærbusken sidst fik
     * et nyt bær.
     */
    private int turnsWithoutBerries = 0; // Tæller, hvor mange ture der er gået, siden bærbusken sidst har fået et nyt bær.

    /**
     * Opretter en ny busk.
     *
     * @param isBerryBush true hvis busken er en bærbusk, false hvis den er en almindelig busk.
     */
    public Bush (boolean isBerryBush) {   // true = bærbusk, false = almindelig busk.
        this.isBerryBush = isBerryBush; 
    } 

    /**
     * Forsøger at spise fra busken.
     *
     * For en bærbusk reduceres antallet af bær med én, hvis der
     * er bær tilbage. For en almindelig busk kan den altid spises,
     * men forsvinder derefter fra simulationen.
     *
     * @return true hvis busken kunne spises fra, ellers false.
     */
    public boolean eat() {
        if (isBerryBush) {
            if (berries > 0) {
                berries--;
                return true;
            }
            return false;
        }
        return true; // en almindelig busk kan altid spises, men forsvinder derefter.
    }

    /**
     * Opdaterer buskens tilstand i simulationen.
     *
     * Hvis busken er en bærbusk og har færre end tre bær,
     * tælles antallet af ture siden sidste bær blev gendannet.
     * Efter fem ture tilføjes ét nyt bær.
     *
     * @param world Den verden, som busken befinder sig i.
     */
    @Override
    public void act(World world) {  // Busken får nye bær efter 5 ture.
        if (isBerryBush && berries < 3) {
            turnsWithoutBerries++;
            
            if (turnsWithoutBerries >= 5) {
                berries++;
                turnsWithoutBerries = 0;
            }
        }
    }

    /**
     * Returnerer den energiværdi, som en dyre kan få ved at spise fra busken.
     *
     * @return Energi-værdien for busken.
     */
    public double getEnergyValue() {
        if (isBerryBush) {
            return 1.5;
        }
        return 0.5;
    }

    /**
     * Undersøger, om busken er en bærbusk.
     *
     * @return true hvis busken er en bærbusk,
     *         ellers false.
     */ 
     public boolean isBerryBush() {
        return isBerryBush;
    }

    /**
     * Henter information om buskens visuelle udseende
     * i simulationen.
     *
     * Bærbuske med mindst ét bær vises med grafikken
     * "bush-berries". Ellers vises busken med grafikken "bush".
     *
     * @return DisplayInformation med buskens farve og grafik.
     */
    @Override
    public DisplayInformation getInformation() {
        if (isBerryBush && berries > 0) {
            return new DisplayInformation(Color.GREEN, "bush-berries");
        }

        return new DisplayInformation(Color.GREEN, "bush");
    }
}



