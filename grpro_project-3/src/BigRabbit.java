import itumulator.world.Location;
import itumulator.world.World;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Repræsenterer en voksen kanin i simulationen.
 *
 * BigRabbit kan bevæge sig rundt, spise græs, reproducere sig
 * og søge ly i et hul om natten.
 * Kaninen dør, hvis dens energi når nul, eller hvis den ikke
 * har spist i tre dagture.
 */
public class BigRabbit extends Animal {

    /**
     * Angiver, om kaninen allerede har reproduceret i den
     * aktuelle nattecyklus.
     */
    private boolean hasReproduced = false; 

    /**
     * Opretter en voksen kanin med en bestemt alder og energi.
     *
     * @param age Kaninens startalder.
     * @param energy Kaninens starte energiniveau.
     */
    public BigRabbit(int age, double energy) {
        this.age = age;
        this.energy = energy;
    }

    /**
     * Angiver den mængde kød, som kaninen efterlader,
     * når den dør.
     *
     * @return Kaninens kødmængde, som er 2.
     */
    @Override
    protected int getMeatAmount() {
        return 2; 
    }

    /**
     * Udfører kaninens handlinger i simulationen.
     *
     * Om dagen vågner kaninen og bevæger sig rundt for at finde
     * græs. Om natten forsøger den at reproducere sig og søge
     * ly i et hul.
     *
     * Kaninens alder og energi opdateres undervejs.
     * Den dør, hvis energien når nul, eller hvis den ikke har
     * spist i tre dagture.
     *
     * @param world Den verden, som kaninen befinder sig i.
     */
    @Override
    public void act(World world) {
        if (world.isDay()) {
            wakeUp(world);
        }
        
        if (!world.isOnTile(this)) {
            if(world.isNight()) {
                wasNight = true;
            }
            return;
        }

        if(!updateAge(world)) {
            return; // Afslutter metoden, hvis kaninen er død.
        }
        
        if(world.isNight() && !hasReproduced) {
            reproduce(world); // Reproducerer kun om natten og hvis den ikke allerede har reproduceret i denne cyklus
        }

        if(world.isDay()) {
            hasReproduced = false; // Reset reproduktion  om dagen
        }

         if (world.isNight()) {
            getHole(world);
            moveTowardHole(world);
            sleepIfInHole(world);
        } else {
            moveRandomly(world);

            if (eatGrass(world)) {
                dayTurnsWithoutFood = 0; // Græs nulstiller tælleren
            } else {
                dayTurnsWithoutFood++; // Én dagtur uden mad
            }

            if (energy <= 0 || dayTurnsWithoutFood >= 3) {
                die(world);
                return;
            }
        }
        
        wasNight = world.isNight(); 
    }   

    /**
     * Forsøger at reproducere kaninen ved at oprette en ny
     * SmallRabbit på et tilfældigt ledigt nabofelt.
     * Hvis der ikke findes ledige nabofelter, bliver der
     * ikke oprettet en unge.
     *
     * Kaninen kan kun reproducere én gang i den aktuelle
     * nattecyklus.
     *
     * @param world Den verden, som kaninen befinder sig i.
     */
    public void reproduce(World world) {
        Location location = world.getLocation(this);

        Set<Location> emptyLocations = world.getEmptySurroundingTiles(location);

        if (!emptyLocations.isEmpty()) {
            List<Location> locations = new ArrayList<>(emptyLocations);

            Random random = new Random();
            Location babyLocation = locations.get(random.nextInt(locations.size()));

            world.setTile(babyLocation, new SmallRabbit()); // Placerer baby kaninen på et tilfældigt tomt tile omkring forælderen
            
            hasReproduced = true; // Sætter feltet til true, så kaninen ikke reproducerer igen i denne tur
        }   

    }   
}
