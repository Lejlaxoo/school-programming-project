import java.util.ArrayList;
import java.util.List; 

/**
 * Repræsenterer en flok ulve.
 *
 * Klassen holder styr på flokkens ulve og dens fælles hule.
 * Alle ulve i flokken gemmes i en liste, og flokken kan have
 * én fælles hule.
 */
public class WolfPack { 
    private final List<Wolf> wolves = new ArrayList<>();
    private Hole den;  // Flokkens fælles hule.

    /**
     * Tilføjer en ulv til flokken.
     *
     * @param wolf den ulv, der skal tilføjes til flokken
     */
    public void addWolf(Wolf wolf) {  // Tilføjer en ulv til flokken.
        wolves.add(wolf); 
    }
   
    /**
     * Returnerer listen over ulve i flokken.
     *
     * @return en liste med alle ulvene i flokken
     */
    public List<Wolf> getWolves() {  // Returnerer alle ulvene i flokken.
        return wolves;
    }

    /**
     * Returnerer flokkens fælles hule.
     *
     * @return flokkens hule, eller null hvis flokken ikke har en hule
     */
    public Hole getDen() {  // Returnerer flokkens hule.
        return den;
    }

    /**
     * Angiver flokkens fælles hule.
     *
     * @param den den hule, der skal tilknyttes flokken
     */
    public void setDen(Hole den) { // Gemmer flokkens hule.
        this.den = den;
    }
}


